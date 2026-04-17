
package com.suman.backend.exception;

import static org.springframework.http.HttpStatus.*;

import io.jsonwebtoken.ExpiredJwtException;

import java.util.List;

import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.TypeMismatchException;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.mail.MailSendException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

/**
 * This class is a controller advice that handles exceptions globally for all REST endpoints.
 *
 * <p>It uses various @ExceptionHandler methods to handle specific types of exceptions.
 *
 * <p>It also defines a private method buildResponseEntity() to build the response entity for each
 * exception.
 */
@Order(Ordered.HIGHEST_PRECEDENCE)
@ControllerAdvice
@Slf4j
public class RestExceptionHandler {

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<Object> handleMethodArgumentNotValidException(
      MethodArgumentNotValidException exception) {

    List<String> errorList =
        exception.getBindingResult().getFieldErrors().stream()
            .map(DefaultMessageSourceResolvable::getDefaultMessage)
            .toList();

    ErrorResponse response = new ErrorResponse();
    response.setStatus(UNPROCESSABLE_ENTITY);
    response.setMessage(errorList.toString());
    return buildResponseEntity(response);
  }

  @ExceptionHandler(TypeMismatchException.class)
  public ResponseEntity<Object> handleTypeMismatch(TypeMismatchException exception) {
    ErrorResponse response = new ErrorResponse();
    response.setStatus(NOT_IMPLEMENTED);
    response.setMessage(exception.getMessage());
    return buildResponseEntity(response);
  }

  @ExceptionHandler(ApplicationException.class)
  public ResponseEntity<String> handleApplicationException(
      ApplicationException applicationException) {
    log.error(">>> Application error message {}", applicationException.getMessage());

    ResponseEntity.BodyBuilder responseEntityBuilder =
        ResponseEntity.status(applicationException.getHttpStatus())
            .contentType(MediaType.APPLICATION_JSON);
    if (applicationException.getHttpHeaders() != null) {
      responseEntityBuilder.headers(applicationException.getHttpHeaders());
    }
    return responseEntityBuilder.body(applicationException.getMessage());
  }

  @ExceptionHandler(PasswordDontMatchException.class)
  public ResponseEntity<Object> handlePasswordDontMatchException(
      PasswordDontMatchException exception) {
    ErrorResponse response = new ErrorResponse();
    response.setStatus(BAD_REQUEST);
    response.setMessage(exception.getReason());
    return buildResponseEntity(response);
  }

  @ExceptionHandler(InvalidVerificationCodeException.class)
  public ResponseEntity<Object> handleInvalidVerificationCodeException(
      InvalidVerificationCodeException exception) {
    ErrorResponse response = new ErrorResponse();
    response.setStatus(BAD_REQUEST);
    response.setMessage(exception.getMessage());
    return buildResponseEntity(response);
  }

  @ExceptionHandler(UserNotFoundException.class)
  public ResponseEntity<Object> handleUserNotFoundException(UserNotFoundException exception) {
    ErrorResponse response = new ErrorResponse();
    response.setStatus(BAD_REQUEST);
    response.setMessage(exception.getReason());
    return buildResponseEntity(response);
  }

  @ExceptionHandler(EmailAlreadyExistsException.class)
  public ResponseEntity<Object> handleEmailAlreadyExistsException(
      EmailAlreadyExistsException exception) {
    ErrorResponse response = new ErrorResponse();
    response.setStatus(CONFLICT);
    response.setMessage(exception.getReason());
    return buildResponseEntity(response);
  }

  @ExceptionHandler(AccessDeniedException.class)
  public ResponseEntity<Object> handleAccessDeniedException() {
    ErrorResponse response = new ErrorResponse();
    response.setStatus(FORBIDDEN);
    response.setMessage("You are not authorized to access this resource");
    return buildResponseEntity(response);
  }

  @ExceptionHandler(ExpiredJwtException.class)
  public ResponseEntity<Object> handleExpiredJwtException() {
    ErrorResponse response = new ErrorResponse();
    response.setStatus(REQUEST_TIMEOUT);
    response.setMessage("Session expired, please login again");
    return buildResponseEntity(response);
  }

  @ExceptionHandler(DisabledException.class)
  public ResponseEntity<Object> handleDisabledException() {
    ErrorResponse response = new ErrorResponse();
    response.setStatus(FORBIDDEN);
    response.setMessage("Account is disabled");
    return buildResponseEntity(response);
  }

  @ExceptionHandler(BadCredentialsException.class)
  public ResponseEntity<Object> handleBadCredentialsException() {
    ErrorResponse response = new ErrorResponse();
    response.setStatus(BAD_REQUEST);
    response.setMessage("Invalid credentials");
    return buildResponseEntity(response);
  }

  @ExceptionHandler(AccountLockedException.class)
  public ResponseEntity<Object> handleAccountLockedException(AccountLockedException exception) {
    ErrorResponse response = new ErrorResponse();
    response.setStatus(LOCKED);
    response.setMessage(exception.getReason());
    return buildResponseEntity(response);
  }

  @ExceptionHandler(HttpMessageNotReadableException.class)
  public ResponseEntity<Object> handleHttpMessageNotReadable() {
    ErrorResponse response = new ErrorResponse();
    response.setStatus(BAD_REQUEST);
    response.setMessage("Malformed JSON request");
    return buildResponseEntity(response);
  }

  @ExceptionHandler(RuntimeException.class)
  public ResponseEntity<String> handleRateLimit(RuntimeException ex) {
    if (ex.getMessage().contains("Rate limit exceeded")) {
      return ResponseEntity.status(429).body(ex.getMessage());
    }
    return ResponseEntity.status(500).body(ex.getMessage());
  }

  @ExceptionHandler(MailSendException.class)
  public ResponseEntity<Object> handleUnknownHostException(MailSendException exception) {
    ErrorResponse response = new ErrorResponse();
    response.setStatus(INTERNAL_SERVER_ERROR);
    response.setMessage(
        "An internal server error has occurred when trying to send the mail. "
            + exception.getFailedMessages());
    return buildResponseEntity(response);
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<Object> handleAnyException(Exception exception) {
    ErrorResponse error = new ErrorResponse();
    error.setStatus(INTERNAL_SERVER_ERROR);
    error.setMessage("An internal server error has occurred." + exception.getMessage());
    return buildResponseEntity(error);
  }

  private ResponseEntity<Object> buildResponseEntity(ErrorResponse response) {
    return new ResponseEntity<>(response, response.getStatus());
  }
}
