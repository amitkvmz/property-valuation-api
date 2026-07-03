package com.valuation.portal.dto;

public record LoginResponse(String token, String tokenType) {
  public LoginResponse(String token) {
    this(token, "Bearer");
  }
}
