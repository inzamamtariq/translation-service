package com.digitaltolk.translation.exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Value;

import java.time.OffsetDateTime;
import java.util.List;

@Value
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiError {
    OffsetDateTime timestamp;
    int status;
    String error;
    String message;
    String path;
    List<FieldViolation> violations;

    @Value
    @Builder
    public static class FieldViolation {
        String field;
        String message;
        Object rejectedValue;
    }
}
