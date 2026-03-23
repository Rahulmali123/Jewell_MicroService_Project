package com.jewell.response;

import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

public class ResponseBuilder {

    public static <T> ResponseEntity<SuccessResponse<T>> success(
            HttpStatus status,
            String message,
            T data) {

        return new ResponseEntity<>(
                SuccessResponse.<T>builder()
                        .timestamp(LocalDateTime.now())
                        .status(status.value())
                        .message(message)
                        .data(data)
                        .build(),
                status
        );
    }
}