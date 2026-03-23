package com.jewell.dto;

import lombok.Data;

@Data
public class ProductDto {
    private Long id;
    private String name;
    private Double price;   // Gold rate / product price
    private Double weight;  // In grams
}