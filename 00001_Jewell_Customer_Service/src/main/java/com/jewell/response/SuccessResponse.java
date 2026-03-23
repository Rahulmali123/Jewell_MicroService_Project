package com.jewell.response;

import java.time.LocalDateTime;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SuccessResponse<T> {

    private LocalDateTime timestamp;
    private int status;
    private String message;
    private T data;
}