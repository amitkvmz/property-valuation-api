package com.valuation.portal.dto;

import com.valuation.portal.constants.OrderStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateStatusRequest(@NotNull OrderStatus status, @Size(max = 1000) String remarks) {
}
