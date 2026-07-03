package com.valuation.portal.dto;

import com.valuation.portal.constants.OrderStatus;
import com.valuation.portal.constants.PaymentMode;
import com.valuation.portal.constants.PaymentStatus;
import java.time.Instant;

public record OrderResponse(
        Long id,
        String trackingId,
        CustomerRequest customer,
        PropertyRequest property,
        PaymentMode paymentMode,
        PaymentStatus paymentStatus,
        OrderStatus reportStatus,
        OrderStatus currentStatus,
        Instant createdAt,
        Instant updatedAt
) {
}
