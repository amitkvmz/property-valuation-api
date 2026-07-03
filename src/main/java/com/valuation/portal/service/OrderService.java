package com.valuation.portal.service;

import com.valuation.portal.dto.CreateOrderRequest;
import com.valuation.portal.dto.OrderResponse;
import com.valuation.portal.dto.ReportResponse;
import com.valuation.portal.dto.StatusHistoryResponse;
import com.valuation.portal.dto.UpdateStatusRequest;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

public interface OrderService {
  OrderResponse createOrder(CreateOrderRequest request);

  OrderResponse getOrderByTrackingId(String trackingId);

  List<StatusHistoryResponse> getStatusTimeline(String trackingId);

  ReportResponse getReport(String trackingId);

  Page<OrderResponse> getAdminOrders(Pageable pageable);

  OrderResponse getAdminOrder(Long id);

  OrderResponse updateOrderStatus(Long id, UpdateStatusRequest request, String updatedBy);

  ReportResponse uploadReport(Long id, MultipartFile file, String remarks, String uploadedBy);

  OrderResponse unlockReport(Long id, String updatedBy);
}
