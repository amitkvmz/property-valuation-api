package com.valuation.portal.dto;

import java.math.BigDecimal;

public record PaymentOrderResponse(String razorpayOrderId, String currency, BigDecimal amount, String keyId) {
}
