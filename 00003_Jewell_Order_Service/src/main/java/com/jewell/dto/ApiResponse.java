package com.jewell.dto;

import lombok.Data;

@Data
public class ApiResponse<T> {
    private T data;
    private String message;
    private Integer status;
    private String timestamp;
}