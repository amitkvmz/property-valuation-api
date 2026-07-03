package com.valuation.portal.controller;

import com.valuation.portal.dto.ApiResponse;
import com.valuation.portal.dto.DashboardResponse;
import com.valuation.portal.dto.LoginRequest;
import com.valuation.portal.dto.LoginResponse;
import com.valuation.portal.exception.UnauthorizedException;
import com.valuation.portal.repository.PaymentRepository;
import com.valuation.portal.repository.ValuationOrderRepository;
import com.valuation.portal.security.JwtService;
import com.valuation.portal.repository.AdminUserRepository;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {
  private final AuthenticationManager authenticationManager;
  private final JwtService jwtService;
  private final AdminUserRepository adminUserRepository;
  private final ValuationOrderRepository orderRepository;
  private final PaymentRepository paymentRepository;

  @PostMapping("/login")
  public ResponseEntity<ApiResponse<LoginResponse>> login(@Valid @RequestBody LoginRequest request) {
    Authentication authentication = authenticationManager.authenticate(
        new UsernamePasswordAuthenticationToken(request.username(), request.password()));
    if (!authentication.isAuthenticated()) {
      throw new UnauthorizedException("Invalid credentials");
    }
    String token = jwtService
        .generateToken((org.springframework.security.core.userdetails.UserDetails) authentication.getPrincipal());
    return ResponseEntity.ok(ApiResponse.success("Login successful", new LoginResponse(token)));
  }

  @GetMapping("/dashboard")
  public ResponseEntity<ApiResponse<DashboardResponse>> dashboard() {
    Instant startOfDay = Instant.now().truncatedTo(ChronoUnit.DAYS);
    long pending = orderRepository.countByCurrentStatus(com.valuation.portal.constants.OrderStatus.PAYMENT_PENDING);
    long completed = orderRepository.countByCurrentStatus(com.valuation.portal.constants.OrderStatus.COMPLETED);
    BigDecimal revenue = paymentRepository.sumAmountByStatus(com.valuation.portal.constants.PaymentStatus.PAID);
    long todaysOrders = orderRepository.countByCreatedAtBetween(startOfDay, Instant.now());
    return ResponseEntity.ok(ApiResponse.success("Dashboard fetched",
        new DashboardResponse(pending, completed, revenue, todaysOrders)));
  }
}
