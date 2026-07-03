package com.valuation.portal.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController {

  @GetMapping("/")
  public String home() {
    return "Property Valuation API is running";
  }

  @RequestMapping(value = "/", method = RequestMethod.HEAD)
  public ResponseEntity<Void> head() {
    return ResponseEntity.ok().build();
  }
}