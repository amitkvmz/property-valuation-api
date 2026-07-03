package com.valuation.portal.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ContactRequest(
        @NotBlank @Size(max = 120) String name,
        @Email @NotBlank @Size(max = 160) String email,
        @NotBlank @Size(max = 20) String mobile,
        @NotBlank @Size(max = 1000) String message
) {
}
