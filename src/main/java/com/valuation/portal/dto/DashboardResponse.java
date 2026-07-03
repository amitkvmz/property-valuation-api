package com.valuation.portal.dto;

import java.math.BigDecimal;

public record DashboardResponse(long pending, long completed, BigDecimal revenue, long todaysOrders) {
}
