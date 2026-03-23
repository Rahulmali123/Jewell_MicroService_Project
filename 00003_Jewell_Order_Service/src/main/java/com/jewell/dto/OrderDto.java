package com.jewell.dto;

import lombok.Data;

@Data
public class OrderDto {

    private Long id;
    private Long productId;
    private Long customerId;
    private Long karigarId;
    private Integer quantity;
    private Double returnWeight;
    private Double wastage;
    private Double labourCharge;
    private Double gst;
    private Double discount;
    private Double originalGoldWeight;
    private Double totalGoldWeight;
    private Double totalAmount;
    private String invoiceNumber;
    private String customerName;
    private String productName;
    private String karigarName;
}