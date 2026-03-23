package com.jewell.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.jewell.dto.CustomerDto;
import com.jewell.response.ResponseBuilder;
import com.jewell.response.SuccessResponse;
import com.jewell.service.CustomerService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    @Autowired
    private CustomerService customerService;

    // =========================
    // ✅ CREATE CUSTOMER
    // =========================
    @PostMapping
    public ResponseEntity<SuccessResponse<CustomerDto>> createCustomer(
            @Valid @RequestBody CustomerDto dto) {

        CustomerDto created = customerService.createCustomer(dto);

        return ResponseBuilder.success(
                HttpStatus.CREATED,
                "Customer created successfully ✅",
                created
        );
    }

    // =========================
    // ✅ GET CUSTOMER BY ID
    // =========================
    @GetMapping("/{id}")
    public ResponseEntity<SuccessResponse<CustomerDto>> getById(@PathVariable Long id) {

        CustomerDto customer = customerService.getCustomerById(id);

        return ResponseBuilder.success(
                HttpStatus.OK,
                "Customer fetched successfully ✅",
                customer
        );
    }

    // =========================
    // ✅ GET ALL CUSTOMERS (Pagination)
    // =========================
    @GetMapping
    public ResponseEntity<SuccessResponse<Page<CustomerDto>>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Page<CustomerDto> customers = customerService.getAllCustomers(page, size);

        return ResponseBuilder.success(
                HttpStatus.OK,
                "Customers fetched successfully ✅",
                customers
        );
    }

    // =========================
    // ✅ UPDATE CUSTOMER
    // =========================
    @PutMapping("/{id}")
    public ResponseEntity<SuccessResponse<CustomerDto>> update(
            @PathVariable Long id,
            @Valid @RequestBody CustomerDto dto) {

        CustomerDto updated = customerService.updateCustomer(id, dto);

        return ResponseBuilder.success(
                HttpStatus.OK,
                "Customer updated successfully ✅",
                updated
        );
    }

    // =========================
    // ✅ DELETE CUSTOMER
    // =========================
    @DeleteMapping("/{id}")
    public ResponseEntity<SuccessResponse<String>> delete(@PathVariable Long id) {

        customerService.deleteCustomer(id);

        return ResponseBuilder.success(
                HttpStatus.OK,
                "Customer deleted successfully with id: " + id,
                null
        );
    }
}