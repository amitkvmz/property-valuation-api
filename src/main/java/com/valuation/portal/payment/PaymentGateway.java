package com.valuation.portal.payment;

import java.math.BigDecimal;

public interface PaymentGateway {
    GatewayOrder createOrder(String receipt, BigDecimal amount);

    boolean verifyWebhook(String payload, String signature);
}
