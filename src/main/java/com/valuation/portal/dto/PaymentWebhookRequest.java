package com.valuation.portal.dto;

public record PaymentWebhookRequest(String razorpayOrderId, String razorpayPaymentId, String signature, String status) {
}
