package com.jewell.entity;

import java.time.LocalDate;

import com.jewell.enums.Status;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "karagir_work")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class KaragirWork {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long karagirId;

    // 🔥 ADD THIS (CRITICAL)
    private Long orderId;

    private Double issueWeight;
    private Double returnWeight;
    private Double wastage;
    private Double labourCharge;

    private LocalDate issueDate;
    private LocalDate returnDate;

    @Enumerated(EnumType.STRING)
    private Status status;
}