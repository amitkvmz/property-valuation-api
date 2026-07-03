package com.valuation.portal.dto;

import com.valuation.portal.constants.PaymentMode;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public record CreateOrderRequest(
        @Valid @NotNull CustomerRequest customer,
        @Valid @NotNull PropertyRequest property,
        @NotNull PaymentMode paymentMode
) {
}
