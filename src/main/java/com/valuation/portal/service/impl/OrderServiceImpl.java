package com.valuation.portal.service.impl;

import com.valuation.portal.constants.OrderStatus;
import com.valuation.portal.constants.PaymentMode;
import com.valuation.portal.constants.PaymentStatus;
import com.valuation.portal.dto.CreateOrderRequest;
import com.valuation.portal.dto.OrderResponse;
import com.valuation.portal.dto.ReportResponse;
import com.valuation.portal.dto.StatusHistoryResponse;
import com.valuation.portal.dto.UpdateStatusRequest;
import com.valuation.portal.email.EmailService;
import com.valuation.portal.entity.Customer;
import com.valuation.portal.entity.Payment;
import com.valuation.portal.entity.Property;
import com.valuation.portal.entity.Report;
import com.valuation.portal.entity.StatusHistory;
import com.valuation.portal.entity.ValuationOrder;
import com.valuation.portal.exception.BadRequestException;
import com.valuation.portal.exception.NotFoundException;
import com.valuation.portal.mapper.CustomerMapper;
import com.valuation.portal.mapper.OrderMapper;
import com.valuation.portal.mapper.PropertyMapper;
import com.valuation.portal.payment.PaymentGateway;
import com.valuation.portal.repository.CustomerRepository;
import com.valuation.portal.repository.PaymentRepository;
import com.valuation.portal.repository.PropertyRepository;
import com.valuation.portal.repository.ReportRepository;
import com.valuation.portal.repository.StatusHistoryRepository;
import com.valuation.portal.repository.UploadedDocumentRepository;
import com.valuation.portal.repository.ValuationOrderRepository;
import com.valuation.portal.service.OrderService;
import com.valuation.portal.storage.StorageService;
import com.valuation.portal.tracking.TrackingIdGenerator;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {
  private final ValuationOrderRepository orderRepository;
  private final CustomerRepository customerRepository;
  private final PropertyRepository propertyRepository;
  private final PaymentRepository paymentRepository;
  private final ReportRepository reportRepository;
  private final StatusHistoryRepository statusHistoryRepository;
  private final UploadedDocumentRepository uploadedDocumentRepository;
  private final TrackingIdGenerator trackingIdGenerator;
  private final EmailService emailService;
  private final StorageService storageService;
  private final PaymentGateway paymentGateway;
  private final CustomerMapper customerMapper;
  private final PropertyMapper propertyMapper;
  private final OrderMapper orderMapper;

  @Override
  @Transactional
  public OrderResponse createOrder(CreateOrderRequest request) {
    Customer customer = customerRepository.save(customerMapper.toEntity(request.customer()));
    Property property = propertyMapper.toEntity(request.property());
    property.setCustomer(customer);
    property = propertyRepository.save(property);

    ValuationOrder order = new ValuationOrder();
    order.setTrackingId(trackingIdGenerator.nextTrackingId());
    order.setCustomer(customer);
    order.setProperty(property);
    order.setPaymentMode(request.paymentMode());
    order.setPaymentStatus(PaymentStatus.PENDING);
    order.setReportStatus(OrderStatus.SUBMITTED);
    order.setCurrentStatus(
        request.paymentMode() == PaymentMode.NOT_REQUIRED ? OrderStatus.COMPLETED : OrderStatus.PAYMENT_PENDING);
    order = orderRepository.save(order);

    createStatusHistory(order, order.getCurrentStatus(), "Order submitted", "system");

    Payment payment = new Payment();
    payment.setOrder(order);
    payment.setAmount(BigDecimal.ZERO);
    payment.setStatus(PaymentStatus.PENDING);
    payment.setPaymentMode(request.paymentMode());
    paymentRepository.save(payment);

    emailService.orderSubmitted(order);
    return orderMapper.toDto(order);
  }

  @Override
  @Transactional(readOnly = true)
  public OrderResponse getOrderByTrackingId(String trackingId) {
    ValuationOrder order = orderRepository.findByTrackingId(trackingId)
        .orElseThrow(() -> new NotFoundException("Order not found"));
    return orderMapper.toDto(order);
  }

  @Override
  @Transactional(readOnly = true)
  public List<StatusHistoryResponse> getStatusTimeline(String trackingId) {
    return statusHistoryRepository.findByOrderTrackingIdOrderByUpdatedAtAsc(trackingId).stream()
        .map(history -> new StatusHistoryResponse(history.getStatus(), history.getRemarks(), history.getUpdatedBy(),
            history.getUpdatedAt()))
        .toList();
  }

  @Override
  @Transactional(readOnly = true)
  public ReportResponse getReport(String trackingId) {
    ValuationOrder order = orderRepository.findByTrackingId(trackingId)
        .orElseThrow(() -> new NotFoundException("Order not found"));
    Report report = reportRepository.findByOrderId(order.getId()).orElse(null);
    if (report == null || report.isLocked()) {
      return new ReportResponse(null, null, true);
    }
    return new ReportResponse(report.getCloudinaryUrl(), report.getRemarks(), false);
  }

  @Override
  @Transactional(readOnly = true)
  public Page<OrderResponse> getAdminOrders(Pageable pageable) {
    return orderRepository.findAll(pageable).map(orderMapper::toDto);
  }

  @Override
  @Transactional(readOnly = true)
  public OrderResponse getAdminOrder(Long id) {
    return orderRepository.findById(id)
        .map(orderMapper::toDto)
        .orElseThrow(() -> new NotFoundException("Order not found"));
  }

  @Override
  @Transactional
  public OrderResponse updateOrderStatus(Long id, UpdateStatusRequest request, String updatedBy) {
    ValuationOrder order = orderRepository.findById(id)
        .orElseThrow(() -> new NotFoundException("Order not found"));
    order.setCurrentStatus(request.status());
    if (request.status() == OrderStatus.COMPLETED) {
      order.setReportStatus(OrderStatus.COMPLETED);
      order.setPaymentStatus(PaymentStatus.PAID);
    }
    orderRepository.save(order);
    createStatusHistory(order, request.status(), request.remarks(), updatedBy);
    return orderMapper.toDto(order);
  }

  @Override
  @Transactional
  public ReportResponse uploadReport(Long id, MultipartFile file, String remarks, String uploadedBy) {
    ValuationOrder order = orderRepository.findById(id)
        .orElseThrow(() -> new NotFoundException("Order not found"));
    if (file == null || file.isEmpty()) {
      throw new BadRequestException("Report file is required");
    }
    var storedFile = storageService.upload(file, "reports/" + order.getTrackingId());
    Report report = reportRepository.findByOrderId(order.getId()).orElseGet(Report::new);
    report.setOrder(order);
    report.setCloudinaryUrl(storedFile.url());
    report.setRemarks(remarks);
    report.setLocked(true);
    reportRepository.save(report);
    createStatusHistory(order, OrderStatus.REPORT_UPLOADED, remarks, uploadedBy);
    return new ReportResponse(storedFile.url(), remarks, true);
  }

  @Override
  @Transactional
  public OrderResponse unlockReport(Long id, String updatedBy) {
    ValuationOrder order = orderRepository.findById(id)
        .orElseThrow(() -> new NotFoundException("Order not found"));
    Report report = reportRepository.findByOrderId(order.getId())
        .orElseThrow(() -> new NotFoundException("Report not found"));
    report.setLocked(false);
    reportRepository.save(report);
    createStatusHistory(order, OrderStatus.COMPLETED, "Report unlocked", updatedBy);
    emailService.reportAvailable(order);
    return orderMapper.toDto(order);
  }

  private void createStatusHistory(ValuationOrder order, OrderStatus status, String remarks, String updatedBy) {
    StatusHistory history = new StatusHistory();
    history.setOrder(order);
    history.setStatus(status);
    history.setRemarks(remarks);
    history.setUpdatedBy(updatedBy);
    statusHistoryRepository.save(history);
  }
}
