
package com.suman.backend.requests;

import com.suman.backend.config.passvalidator.ValidPassword;
import com.suman.backend.entity.Role;
import com.suman.backend.entity.User;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;

import org.hibernate.validator.constraints.Length;

public record RegisterRequest(
    @Length(
            min = 3,
            max = 16,
            message = "first name length should be less than 16 and more than 3 ")
        String firstName,
    @Length(min = 3, max = 16, message = "last name length should be less than 16 and more than 3 ")
        String lastName,
    @Email(message = "Email should be valid")
        @NotNull(message = "Email shouldn't be null")
        @Length(min = 3, message = "email length should be more than 10 ")
        String email,
    @NotNull(message = "Password shouldn't be null ")
        @Length(
            min = 8,
            max = 16,
            message = "password length should be more than 8 and less than 16")
        @ValidPassword
        String password,
    @ValidPassword @NotNull String confirmPassword,
    boolean mfaenabled,
    Role role) {
  public User toUser() {
    return User.builder()
        .firstName(firstName)
        .lastName(lastName)
        .email(email)
        .password(password)
        .confirmPassword(confirmPassword)
        .role(role)
        .accountNonLocked(true)
        .enabled(false)
        .failedAttempts(0)
        .build();
  }
}
