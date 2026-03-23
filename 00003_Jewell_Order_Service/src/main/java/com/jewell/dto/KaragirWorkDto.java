package com.jewell.dto;

import java.time.LocalDate;

import lombok.Data;

@Data
public class KaragirWorkDto {

    private Long karagirId;
    private Long orderId;
    private String productName;
    private Double issueWeight;
    private Double labourCharge;
    private LocalDate issueDate;
}