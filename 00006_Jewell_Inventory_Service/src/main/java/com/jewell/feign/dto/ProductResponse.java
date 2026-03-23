package com.jewell.feign.dto;

import com.jewell.dto.ProductDto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductResponse {
    private ProductDto data;
    private String message;
    private int status;
    private String timestamp;
}