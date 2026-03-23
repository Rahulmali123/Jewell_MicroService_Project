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
@Table(name = "karigar_services")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class KarigarService {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

	private String phone;

	private String address;

	private String specialization;
	// Example: Gold Work, Diamond Setting, Polishing
}