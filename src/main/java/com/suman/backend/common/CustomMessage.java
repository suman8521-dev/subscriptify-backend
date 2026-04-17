
package com.suman.backend.common;

public enum CustomMessage {
  ERROR("Oops! Something went wrong. Please try again later."),
    CAPTCHA_SUCCESS("Captcha verification successful."),
    CAPTCHA_FAILED("Captcha verification failed.");
  private String message;

  private CustomMessage(String message) {
    this.message = message;
  }

  public String getMessage() {
    return message;
  }
}
