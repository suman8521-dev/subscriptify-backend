package com.suman.backend.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;

import lombok.Builder;
import lombok.Value;

/**
 * General object to include errors details in the API response
 *
 * @author suman kumar jha
 */
@Value
@Builder(builderClassName = "Builder")
@JsonDeserialize(builder = Error.Builder.class)
public class Error {

  /** optional field on which error is reported */
  @JsonInclude(Include.NON_NULL)
  String field;

  /** error message */
  @JsonInclude(Include.NON_NULL)
  String message;

  @JsonPOJOBuilder(withPrefix = "")
  public static class Builder {}
}
