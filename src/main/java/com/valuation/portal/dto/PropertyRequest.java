package com.valuation.portal.dto;

import com.valuation.portal.constants.PropertyType;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record PropertyRequest(
        @NotNull PropertyType propertyType,
        @NotBlank @Size(max = 700) String propertyAddress,
        @NotNull @Positive BigDecimal area,
        @NotBlank @Size(max = 80) String ownershipType,
        @NotBlank @Size(max = 160) String purpose,
        @DecimalMin("-90.0") @DecimalMax("90.0") BigDecimal latitude,
        @DecimalMin("-180.0") @DecimalMax("180.0") BigDecimal longitude
) {
}
