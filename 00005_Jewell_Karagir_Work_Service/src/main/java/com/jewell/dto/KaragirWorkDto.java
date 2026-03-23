package com.jewell.dto;

import java.time.LocalDate;

import com.jewell.enums.Status;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class KaragirWorkDto {

    private Long id;

    @NotNull(message = "Karagir ID is required")
    private Long karagirId;

    @NotNull(message = "Order ID is required")
    private Long orderId;

    @Positive(message = "Issue weight must be positive")
    private Double issueWeight;

    private Double returnWeight;
    private Double wastage;
    private Double labourCharge;

    private LocalDate issueDate;
    private LocalDate returnDate;

    private Status status;
}