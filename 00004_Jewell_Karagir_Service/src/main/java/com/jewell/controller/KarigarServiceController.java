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

import com.jewell.dto.KarigarServiceDto;
import com.jewell.response.ResponseBuilder;
import com.jewell.response.SuccessResponse;
import com.jewell.service.KarigarServiceService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/karigar-services")
public class KarigarServiceController {

    @Autowired
    private KarigarServiceService service;

    // =========================
    // ✅ CREATE
    // =========================
    @PostMapping
    public ResponseEntity<SuccessResponse<KarigarServiceDto>> create(
            @Valid @RequestBody KarigarServiceDto dto) {

        KarigarServiceDto data = service.createService(dto);

        return ResponseBuilder.success(
                HttpStatus.CREATED,
                "Karigar Service created successfully ✅",
                data
        );
    }

    // =========================
    // ✅ GET BY ID
    // =========================
    @GetMapping("/{id}")
    public ResponseEntity<SuccessResponse<KarigarServiceDto>> getById(@PathVariable Long id) {

        KarigarServiceDto data = service.getServiceById(id);

        return ResponseBuilder.success(
                HttpStatus.OK,
                "Karigar Service fetched successfully ✅",
                data
        );
    }

    // =========================
    // ✅ GET ALL (PAGINATION)
    // =========================
    @GetMapping
    public ResponseEntity<SuccessResponse<Page<KarigarServiceDto>>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Page<KarigarServiceDto> data = service.getAllServices(page, size);

        return ResponseBuilder.success(
                HttpStatus.OK,
                "Karigar Services fetched successfully ✅",
                data
        );
    }

    // =========================
    // ✅ UPDATE
    // =========================
    @PutMapping("/{id}")
    public ResponseEntity<SuccessResponse<KarigarServiceDto>> update(
            @PathVariable Long id,
            @Valid @RequestBody KarigarServiceDto dto) {

        KarigarServiceDto data = service.updateService(id, dto);

        return ResponseBuilder.success(
                HttpStatus.OK,
                "Karigar Service updated successfully ✅",
                data
        );
    }

    // =========================
    // ✅ DELETE
    // =========================
    @DeleteMapping("/{id}")
    public ResponseEntity<SuccessResponse<String>> delete(@PathVariable Long id) {

        service.deleteService(id);

        return ResponseBuilder.success(
                HttpStatus.OK,
                "Karigar Service deleted successfully with id: " + id,
                null
        );
    }
}