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

import com.jewell.dto.InventoryDto;
import com.jewell.response.ResponseBuilder;
import com.jewell.response.SuccessResponse;
import com.jewell.service.InventoryService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    @Autowired
    private InventoryService service;

    // =========================
    // ✅ CREATE
    // =========================
    @PostMapping
    public ResponseEntity<SuccessResponse<InventoryDto>> create(
            @Valid @RequestBody InventoryDto dto) {

        InventoryDto data = service.createInventory(dto);

        return ResponseBuilder.success(
                HttpStatus.CREATED,
                "Inventory created successfully ✅",
                data
        );
    }

    // =========================
    // ✅ GET BY ID
    // =========================
    @GetMapping("/{id}")
    public ResponseEntity<SuccessResponse<InventoryDto>> getById(@PathVariable Long id) {

        InventoryDto data = service.getInventoryById(id);

        return ResponseBuilder.success(
                HttpStatus.OK,
                "Inventory fetched successfully ✅",
                data
        );
    }

    // =========================
    // ✅ GET ALL (PAGINATION)
    // =========================
    @GetMapping
    public ResponseEntity<SuccessResponse<Page<InventoryDto>>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Page<InventoryDto> data = service.getAllInventory(page, size);

        return ResponseBuilder.success(
                HttpStatus.OK,
                "Inventory list fetched successfully ✅",
                data
        );
    }

    // =========================
    // ✅ UPDATE
    // =========================
    @PutMapping("/{id}")
    public ResponseEntity<SuccessResponse<InventoryDto>> update(
            @PathVariable Long id,
            @Valid @RequestBody InventoryDto dto) {

        InventoryDto data = service.updateInventory(id, dto);

        return ResponseBuilder.success(
                HttpStatus.OK,
                "Inventory updated successfully ✅",
                data
        );
    }

    // =========================
    // ✅ DELETE
    // =========================
    @DeleteMapping("/{id}")
    public ResponseEntity<SuccessResponse<String>> delete(@PathVariable Long id) {

        service.deleteInventory(id);

        return ResponseBuilder.success(
                HttpStatus.OK,
                "Inventory deleted successfully with id: " + id,
                null
        );
    }

    // =========================
    // 🔥 REDUCE INVENTORY (FOR ORDER SERVICE)
    // =========================
    @PutMapping("/{productId}/reduce")
    public ResponseEntity<SuccessResponse<String>> reduceInventory(
            @PathVariable Long productId,
            @RequestParam Integer quantity) {

        service.reduceInventory(productId, quantity);

        return ResponseBuilder.success(
                HttpStatus.OK,
                "Inventory reduced successfully for productId: " + productId,
                null
        );
    }
} 