package com.valuation.portal.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.valuation.portal.constants.OrderStatus;
import com.valuation.portal.constants.PaymentMode;
import com.valuation.portal.constants.PaymentStatus;
import com.valuation.portal.constants.PropertyType;
import com.valuation.portal.dto.CreateOrderRequest;
import com.valuation.portal.dto.CustomerRequest;
import com.valuation.portal.dto.OrderResponse;
import com.valuation.portal.dto.PropertyRequest;
import com.valuation.portal.email.EmailService;
import com.valuation.portal.entity.Customer;
import com.valuation.portal.entity.Property;
import com.valuation.portal.entity.StatusHistory;
import com.valuation.portal.entity.ValuationOrder;
import com.valuation.portal.payment.PaymentGateway;
import com.valuation.portal.repository.CustomerRepository;
import com.valuation.portal.repository.PaymentRepository;
import com.valuation.portal.repository.PropertyRepository;
import com.valuation.portal.repository.ReportRepository;
import com.valuation.portal.repository.StatusHistoryRepository;
import com.valuation.portal.repository.UploadedDocumentRepository;
import com.valuation.portal.repository.ValuationOrderRepository;
import com.valuation.portal.service.impl.OrderServiceImpl;
import com.valuation.portal.storage.StorageService;
import com.valuation.portal.tracking.TrackingIdGenerator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {
  @Mock
  private ValuationOrderRepository orderRepository;
  @Mock
  private CustomerRepository customerRepository;
  @Mock
  private PropertyRepository propertyRepository;
  @Mock
  private PaymentRepository paymentRepository;
  @Mock
  private ReportRepository reportRepository;
  @Mock
  private StatusHistoryRepository statusHistoryRepository;
  @Mock
  private UploadedDocumentRepository uploadedDocumentRepository;
  @Mock
  private TrackingIdGenerator trackingIdGenerator;
  @Mock
  private EmailService emailService;
  @Mock
  private StorageService storageService;
  @Mock
  private PaymentGateway paymentGateway;

  @InjectMocks
  private OrderServiceImpl orderService;

  @Test
  void createOrderShouldPersistCustomerPropertyAndOrder() {
    CreateOrderRequest request = new CreateOrderRequest(
        new CustomerRequest("Jane Doe", "jane@example.com", "9876543210", "1 Main Road", "Mumbai", "MH", "400001"),
        new PropertyRequest(PropertyType.RESIDENTIAL, "Apt 1", new java.math.BigDecimal("1200"), "Owned", "Self Use",
            new java.math.BigDecimal("19.1"), new java.math.BigDecimal("72.9")),
        PaymentMode.ONLINE);

    when(trackingIdGenerator.nextTrackingId()).thenReturn("PV2026000001");
    when(customerRepository.save(any(Customer.class))).thenAnswer(invocation -> {
      Customer customer = invocation.getArgument(0);
      customer.setId(1L);
      return customer;
    });
    when(propertyRepository.save(any(Property.class))).thenAnswer(invocation -> {
      Property property = invocation.getArgument(0);
      property.setId(2L);
      return property;
    });
    when(orderRepository.save(any(ValuationOrder.class))).thenAnswer(invocation -> {
      ValuationOrder order = invocation.getArgument(0);
      order.setId(3L);
      return order;
    });

    OrderResponse response = orderService.createOrder(request);

    assertThat(response.trackingId()).isEqualTo("PV2026000001");
    assertThat(response.paymentStatus()).isEqualTo(PaymentStatus.PENDING);
    assertThat(response.currentStatus()).isEqualTo(OrderStatus.PAYMENT_PENDING);
    verify(customerRepository).save(any(Customer.class));
    verify(propertyRepository).save(any(Property.class));
    verify(orderRepository).save(any(ValuationOrder.class));
    verify(statusHistoryRepository).save(any(StatusHistory.class));
  }

  @Test
  void testBcrypt() {
    org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder encoder = new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder();
    System.out.println(">>> PASSWORD MATCH: " + encoder.matches("password", "$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy"));
    System.out.println(">>> ADMIN MATCH: " + encoder.matches("admin", "$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy"));
    System.out.println(">>> MOCK ENCODED PASSWORD: " + encoder.encode("password"));
  }
}

