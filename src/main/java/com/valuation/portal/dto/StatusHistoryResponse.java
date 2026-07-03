package com.valuation.portal.dto;

import com.valuation.portal.constants.OrderStatus;
import java.time.Instant;

public record StatusHistoryResponse(OrderStatus status, String remarks, String updatedBy, Instant updatedAt) {
}
