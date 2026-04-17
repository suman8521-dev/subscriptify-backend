package com.suman.backend.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;
import lombok.Builder;
import lombok.Value;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;

import java.util.List;
import java.util.stream.Collectors;

/**
 * General object to wrap the data returned by the services
 *
 * @author suman kumar jha
 */
@Value
@Builder(builderClassName = "Builder")
@JsonDeserialize(builder = ServiceResponse.Builder.class)
public class ServiceResponse<T> {

    /** boolean to identify API success / failure */
    boolean success;

    /** optional message */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    String message;

    /** data node which will wraps the actual resource(s) details */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    T data;

    /**
     * optional error collection use when API can return multiple errors, like error on form fields
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    List<Error> errors;

    @JsonPOJOBuilder(withPrefix = "")
    public static class Builder<T> {

        /**
         * Method to set validation errors
         *
         * @param allErrors - list of validation errors
         * @return
         */
        public Builder<T> objectErrors(List<ObjectError> allErrors) {
            this.errors =
                    allErrors.stream()
                            .map(
                                    e -> {
                                        if (e instanceof FieldError) {
                                            return Error.builder()
                                                    .field(((FieldError) e).getField())
                                                    .message(e.getDefaultMessage())
                                                    .build();
                                        } else {
                                            return Error.builder()
                                                    .field(e.getObjectName())
                                                    .message(e.getDefaultMessage())
                                                    .build();
                                        }
                                    })
                            .collect(Collectors.toList());
            return this;
        }
    }
}
