package com.valuation.portal.controller;

import com.valuation.portal.dto.ApiResponse;
import com.valuation.portal.dto.CreatePaymentRequest;
import com.valuation.portal.dto.PaymentOrderResponse;
import com.valuation.portal.dto.PaymentWebhookRequest;
import com.valuation.portal.entity.Payment;
import com.valuation.portal.entity.ValuationOrder;
import com.valuation.portal.exception.NotFoundException;
import com.valuation.portal.payment.PaymentGateway;
import com.valuation.portal.repository.PaymentRepository;
import com.valuation.portal.repository.ValuationOrderRepository;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/payment")
@RequiredArgsConstructor
public class PaymentController {
  private final PaymentGateway paymentGateway;
  private final ValuationOrderRepository orderRepository;
  private final PaymentRepository paymentRepository;

  @PostMapping("/create")
  public ResponseEntity<ApiResponse<PaymentOrderResponse>> createPayment(
      @Valid @RequestBody CreatePaymentRequest request) {
    ValuationOrder order = orderRepository.findByTrackingId(request.trackingId())
        .orElseThrow(() -> new NotFoundException("Order not found"));
    Payment payment = paymentRepository.findByRazorpayOrderId(request.trackingId()).orElseGet(Payment::new);
    payment.setOrder(order);
    payment.setAmount(request.amount());
    paymentRepository.save(payment);
    var gatewayOrder = paymentGateway.createOrder(order.getTrackingId(), request.amount());
    payment.setRazorpayOrderId(gatewayOrder.id());
    payment.setStatus(com.valuation.portal.constants.PaymentStatus.CREATED);
    paymentRepository.save(payment);
    return ResponseEntity.ok(ApiResponse.success("Payment order created",
        new PaymentOrderResponse(payment.getRazorpayOrderId(), "INR", request.amount(), "placeholder")));
  }

  @PostMapping("/webhook")
  public ResponseEntity<ApiResponse<String>> webhook(@RequestBody PaymentWebhookRequest request) {
    Payment payment = paymentRepository.findByRazorpayOrderId(request.razorpayOrderId())
        .orElseThrow(() -> new NotFoundException("Payment not found"));
    payment.setRazorpayPaymentId(request.razorpayPaymentId());
    payment.setStatus(com.valuation.portal.constants.PaymentStatus.PAID);
    paymentRepository.save(payment);
    ValuationOrder order = payment.getOrder();
    order.setPaymentStatus(com.valuation.portal.constants.PaymentStatus.PAID);
    order.setCurrentStatus(com.valuation.portal.constants.OrderStatus.COMPLETED);
    orderRepository.save(order);
    return ResponseEntity.ok(ApiResponse.success("Payment verified", "ok"));
  }
}
