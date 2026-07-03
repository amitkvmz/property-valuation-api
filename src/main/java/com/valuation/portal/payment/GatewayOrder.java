package com.valuation.portal.payment;

import java.math.BigDecimal;

public record GatewayOrder(String id, BigDecimal amount, String currency) {
}
