package com.suman.backend.exception;

import static com.suman.backend.common.ApplicationConstants.MESSAGE;
import static com.suman.backend.common.ApplicationConstants.SUCCESS;

import java.util.HashMap;
import java.util.Map;

import lombok.Data;
import lombok.EqualsAndHashCode;

import org.antlr.v4.runtime.misc.NotNull;
import org.json.JSONObject;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;

@Data
@EqualsAndHashCode(callSuper = false)
public class ApplicationException extends RuntimeException {

  private final HttpStatus httpStatus;
  private HttpHeaders httpHeaders;
  private Map<String, String> errorResponseParamMap = new HashMap<>();
  private boolean forwardErrorResponse;

  /**
   * @param message
   */
  public ApplicationException(@NotNull final String message) {
    super(message);
    this.httpStatus = HttpStatus.BAD_REQUEST;
  }

  /**
   * Instantiates a new Application exception.
   *
   * @param message the message
   * @param httpStatus the http status
   */
  public ApplicationException(@NotNull final String message, @NotNull final HttpStatus httpStatus) {
    super(message);
    this.httpStatus = httpStatus;
  }

  public ApplicationException(
      @NotNull final String message,
      @NotNull final HttpStatus httpStatus,
      @NotNull final Map<String, String> errorResponseParamMap) {
    this(message, httpStatus);
    this.errorResponseParamMap = errorResponseParamMap;
  }

  public ApplicationException(
      @NotNull final String message,
      @NotNull final HttpStatus httpStatus,
      @NotNull final boolean forwardErrorResponse) {
    super(message);
    this.httpStatus = httpStatus;
    this.forwardErrorResponse = forwardErrorResponse;
  }

  @Override
  public String getMessage() {
    if (this.forwardErrorResponse && super.getMessage().startsWith("{")) {
      return super.getMessage();
    }
    JSONObject errObj = new JSONObject();
    errObj.put(MESSAGE, super.getMessage());
    errObj.put(SUCCESS, false);
    for (Map.Entry<String, String> es : this.errorResponseParamMap.entrySet()) {
      errObj.put(es.getKey(), es.getValue());
    }
    return errObj.toString();
  }
}
