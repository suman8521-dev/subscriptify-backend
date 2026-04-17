package com.suman.backend.config.passvalidator;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.Set;
import java.util.stream.Collectors;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class PasswordValidator implements ConstraintValidator<ValidPassword, String> {
  private Set<String> commonPasswords;

  @Override
  public void initialize(ValidPassword notCommonPassword) {
    InputStream inputStream = getClass().getResourceAsStream("/common-passwords.txt");

    if (inputStream == null) {
      throw new RuntimeException("Password list file not found in resources.");
    }
    try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
      commonPasswords =
          reader
              .lines()
              .map(String::trim)
              .filter(line -> !line.isEmpty())
              .collect(Collectors.toSet());
    } catch (IOException e) {
      throw new RuntimeException("Failed to load common passwords from file", e);
    }
  }

  @Override
  public boolean isValid(String password, ConstraintValidatorContext constraintValidatorContext) {
    // Check for blank passwords
    if (password == null || password.trim().isEmpty()) {
      addViolation(constraintValidatorContext, "Password cannot be blank");
      return false;
    }
    boolean isValid = true;
    constraintValidatorContext.disableDefaultConstraintViolation();

    // Check for length
    if (password.length() < 10) {
      addViolation(constraintValidatorContext, "Password must be at least 10 characters long");
    }
    // Check for lowercase characters
    if (!password.matches(".*[a-z].*")) {
      addViolation(
          constraintValidatorContext, "Password must contain at least one lowercase character");
      isValid = false;
    }
    // Check for uppercase characters
    if (!password.matches(".*[A-Z].*")) {
      addViolation(
          constraintValidatorContext, "Password must contain at least one uppercase character");
      isValid = false;
    }
    // Check for numbers
    if (!password.matches(".*\\d.*")) {
      addViolation(constraintValidatorContext, "Password must contain at least one number");
      isValid = false;
    }
    // Check for repeating characters
    if (!password.matches("^(?!.*(.)\\1{4,}).*$")) {
      addViolation(
          constraintValidatorContext, "Password must not contain more than 4 repeating characters");
      isValid = false;
    }
    // Check for whitespaces
    if (password.matches(".*\\s.*")) {
      addViolation(constraintValidatorContext, "Password must not contain any whitespaces");
      isValid = false;
    }
    if (!password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?].*")) {
      addViolation(
          constraintValidatorContext, "Password must contain at least one special character");
      isValid = false;
    }
    // Check for common passwords from text file
    if (commonPasswords.contains(password.toLowerCase())) {
      addViolation(
          constraintValidatorContext, "Password is too common. Please choose a stronger password");
      isValid = false;
    }
    return isValid;
  }

  private void addViolation(ConstraintValidatorContext context, String message) {
    context.buildConstraintViolationWithTemplate(message).addConstraintViolation();
  }
}
