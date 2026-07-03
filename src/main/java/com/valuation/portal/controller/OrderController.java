package com.valuation.portal.controller;

import com.valuation.portal.dto.ApiResponse;
import com.valuation.portal.dto.CreateOrderRequest;
import com.valuation.portal.dto.OrderResponse;
import com.valuation.portal.dto.ReportResponse;
import com.valuation.portal.dto.StatusHistoryResponse;
import com.valuation.portal.dto.UpdateStatusRequest;
import com.valuation.portal.service.OrderService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class OrderController {
  private final OrderService orderService;

  @PostMapping("/orders")
  public ResponseEntity<ApiResponse<OrderResponse>> createOrder(@Valid @RequestBody CreateOrderRequest request) {
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(ApiResponse.success("Order Created", orderService.createOrder(request)));
  }

  @GetMapping("/orders/{trackingId}")
  public ResponseEntity<ApiResponse<OrderResponse>> getOrder(@PathVariable String trackingId) {
    return ResponseEntity.ok(ApiResponse.success("Order found", orderService.getOrderByTrackingId(trackingId)));
  }

  @GetMapping("/orders/{trackingId}/status")
  public ResponseEntity<ApiResponse<List<StatusHistoryResponse>>> getStatusTimeline(@PathVariable String trackingId) {
    return ResponseEntity
        .ok(ApiResponse.success("Status timeline fetched", orderService.getStatusTimeline(trackingId)));
  }

  @GetMapping("/orders/{trackingId}/report")
  public ResponseEntity<ApiResponse<ReportResponse>> getReport(@PathVariable String trackingId) {
    return ResponseEntity.ok(ApiResponse.success("Report fetched", orderService.getReport(trackingId)));
  }

  @GetMapping("/admin/orders")
  public ResponseEntity<ApiResponse<Page<OrderResponse>>> getAdminOrders(Pageable pageable) {
    return ResponseEntity.ok(ApiResponse.success("Orders fetched", orderService.getAdminOrders(pageable)));
  }

  @GetMapping("/admin/orders/{id}")
  public ResponseEntity<ApiResponse<OrderResponse>> getAdminOrder(@PathVariable Long id) {
    return ResponseEntity.ok(ApiResponse.success("Order fetched", orderService.getAdminOrder(id)));
  }

  @PutMapping("/admin/orders/{id}/status")
  public ResponseEntity<ApiResponse<OrderResponse>> updateStatus(
      @PathVariable Long id,
      @Valid @RequestBody UpdateStatusRequest request) {
    return ResponseEntity
        .ok(ApiResponse.success("Status updated", orderService.updateOrderStatus(id, request, "admin")));
  }

  @PostMapping("/admin/orders/{id}/report")
  public ResponseEntity<ApiResponse<ReportResponse>> uploadReport(
      @PathVariable Long id,
      @RequestParam("file") MultipartFile file,
      @RequestParam(value = "remarks", required = false) String remarks) {
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(ApiResponse.success("Report uploaded", orderService.uploadReport(id, file, remarks, "admin")));
  }

  @PutMapping("/admin/orders/{id}/unlock")
  public ResponseEntity<ApiResponse<OrderResponse>> unlockReport(@PathVariable Long id) {
    return ResponseEntity.ok(ApiResponse.success("Report unlocked", orderService.unlockReport(id, "admin")));
  }
}
