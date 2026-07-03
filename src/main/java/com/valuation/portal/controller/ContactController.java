package com.valuation.portal.controller;

import com.valuation.portal.dto.ApiResponse;
import com.valuation.portal.dto.ContactRequest;
import com.valuation.portal.email.EmailService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ContactController {
  private final EmailService emailService;

  @PostMapping("/contact")
  public ResponseEntity<ApiResponse<String>> contact(@Valid @RequestBody ContactRequest request) {
    emailService.contactEnquiry(request.name(), request.email(), request.mobile(), request.message());
    return ResponseEntity.ok(ApiResponse.success("Enquiry received", "ok"));
  }
}
