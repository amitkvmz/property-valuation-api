package com.valuation.portal.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CustomerRequest(
        @NotBlank @Size(max = 120) String name,
        @Email @NotBlank @Size(max = 160) String email,
        @Pattern(regexp = "^[6-9]\\d{9}$", message = "mobile must be a valid Indian 10 digit number") String mobile,
        @NotBlank @Size(max = 500) String address,
        @NotBlank @Size(max = 80) String city,
        @NotBlank @Size(max = 80) String state,
        @Pattern(regexp = "^\\d{6}$", message = "pinCode must be 6 digits") String pinCode
) {
}
