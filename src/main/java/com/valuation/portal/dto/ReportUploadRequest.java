package com.valuation.portal.dto;

import jakarta.validation.constraints.Size;

public record ReportUploadRequest(@Size(max = 1000) String remarks) {
}
