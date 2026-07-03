package com.valuation.portal.payment;

import com.razorpay.RazorpayClient;
import com.razorpay.Utils;
import com.valuation.portal.config.AppProperties;
import com.valuation.portal.exception.PaymentException;
import java.math.BigDecimal;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Slf4j
@Component
public class RazorpayPaymentGateway implements PaymentGateway {
    private final AppProperties.Razorpay config;

    public RazorpayPaymentGateway(AppProperties properties) {
        this.config = properties.razorpay();
    }

    @Override
    public GatewayOrder createOrder(String receipt, BigDecimal amount) {
        if (!StringUtils.hasText(config.keyId()) || !StringUtils.hasText(config.keySecret())) {
            log.warn("Razorpay is not configured; returning placeholder order");
            return new GatewayOrder("rzp_placeholder_" + receipt, amount, "INR");
        }
        try {
            RazorpayClient client = new RazorpayClient(config.keyId(), config.keySecret());
            JSONObject request = new JSONObject();
            request.put("amount", amount.multiply(BigDecimal.valueOf(100)).intValueExact());
            request.put("currency", "INR");
            request.put("receipt", receipt);
            var order = client.orders.create(request);
            return new GatewayOrder(order.get("id"), amount, "INR");
        } catch (Exception exception) {
            throw new PaymentException("Unable to create payment order");
        }
    }

    @Override
    public boolean verifyWebhook(String payload, String signature) {
        if (!StringUtils.hasText(config.webhookSecret())) {
            return true;
        }
        try {
            return Utils.verifyWebhookSignature(payload, signature, config.webhookSecret());
        } catch (Exception exception) {
            return false;
        }
    }
}
