package com.suman.backend.exception;

import static org.springframework.http.HttpStatus.LOCKED;

import org.springframework.web.server.ResponseStatusException;

public class AccountLockedException extends ResponseStatusException {
  public AccountLockedException() {
    super(
        LOCKED,
        "Account locked due to multiple failed login attempts. Please contact the administrator.");
  }
}
