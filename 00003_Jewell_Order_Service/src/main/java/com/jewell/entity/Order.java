package com.jewell.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "orders")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long customerId;
    private Long productId;
    private Long karigarId;

    private String customerName;
    private String productName;
    private String karigarName;

    private Integer quantity;
    private Double issueWeight;
    private Double returnWeight;
    private Double wastage;
    private Double originalGoldWeight;
    private Double totalGoldWeight;
    private Double goldRate;
    private Double labourCharge;
    private Double totalAmount;
    private Double gst;
    private Double discount;
    private String invoiceNumber;
}