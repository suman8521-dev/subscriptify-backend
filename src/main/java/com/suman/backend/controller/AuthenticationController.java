package com.suman.backend.controller;

import com.suman.backend.requests.*;
import com.suman.backend.response.web.RateLimited;
import com.suman.backend.service.AuthenticationService;
import com.suman.backend.service.ratelimit.RequestRateLimitService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthenticationController {

  private final AuthenticationService authenticationService;
  private final RequestRateLimitService requestRateLimitService;

  // ------------------ Registration ------------------
  @PostMapping("/register")
  @RateLimited(maxHits = 3, durationMinutes = 1)
  public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request) {
    var respone = authenticationService.registerUser(request);
    if (request.mfaenabled()) {
      return ResponseEntity.ok(respone);
    }
    return ResponseEntity.accepted().build();
  }

  // ------------------ Login ------------------
  @PostMapping("/verify-user")
  public ResponseEntity<String> verifyAccount(@RequestBody VerifyAccountRequest request) {
    authenticationService.verifyUserAccount(request.getEmail(), request.getCode());
    return ResponseEntity.ok("Account verified successfully");
  }

  @PostMapping("/authenticate")
  @RateLimited(maxHits = 13, durationMinutes = 1)
  public ResponseEntity<AuthenticationResponse> authenticate(
      @RequestBody AuthenticationRequest request, HttpServletRequest httpRequest) {
    return ResponseEntity.ok(authenticationService.authenticate(request, httpRequest));
  }

  @PostMapping("/forgot-password")
  @RateLimited(maxHits = 3, durationMinutes = 1)
  public ResponseEntity<String> forgotPassword(@RequestBody ForgotPasswordRequest request) {
    authenticationService.sendResetPasswordCodeToUser(request.getEmail());
    return ResponseEntity.ok("Password reset code sent to your email");
  }

  @PostMapping("/reset-password")
  @RateLimited(maxHits = 3, durationMinutes = 1)
  public ResponseEntity<String> resetPassword(@RequestBody ResetPasswordRequest request) {
    authenticationService.resetPassword(
        request.getEmail(),
        request.getCode(),
        request.getNewPassword(),
        request.getConfirmPassword());
    return ResponseEntity.ok("Password reset successful");
  }

  // ------------------ MFA Verification ------------------
  @PostMapping("/verify-mfa")
  @RateLimited(maxHits = 3, durationMinutes = 1)
  public ResponseEntity<?> verifyCode(@RequestBody VerifyCodeRequest request) {
    return ResponseEntity.ok(authenticationService.veryfyCode(request));
  }

  // ------------------ Enable MFA ------------------
  @PostMapping("/enable-mfa")
  @RateLimited(maxHits = 10, durationMinutes = 1)
  public ResponseEntity<?> enableMFA(@RequestParam String email) {
    var response = authenticationService.enableMFA(email);
    return ResponseEntity.ok(response);
  }

  // ------------------ Refresh Token ------------------
  @PostMapping("/refresh-token")
  @RateLimited(maxHits = 3, durationMinutes = 1)
  public ResponseEntity<?> refreshToken(HttpServletRequest request, HttpServletResponse response) {
    try {
      var authResponse = authenticationService.refreshToken(request, response);
      return ResponseEntity.ok(authResponse);
    } catch (Exception e) {
      return ResponseEntity.status(401).body(e.getMessage());
    }
  }

  @PostMapping("/desable")
  public ResponseEntity<?> disableMFA(@RequestParam String email) {
    authenticationService.disableMFA(email);
    return ResponseEntity.ok("MFA >>> DESABLE");
  }
}
