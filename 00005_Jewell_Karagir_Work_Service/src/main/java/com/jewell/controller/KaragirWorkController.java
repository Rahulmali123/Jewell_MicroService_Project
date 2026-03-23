package com.jewell.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.jewell.dto.KaragirWorkDto;
import com.jewell.response.ResponseBuilder;
import com.jewell.response.SuccessResponse;
import com.jewell.service.KaragirWorkService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/work")
public class KaragirWorkController {

    @Autowired
    private KaragirWorkService service;

    // =========================
    // ✅ CREATE (INTERNAL)
    // =========================
    @PostMapping("/internal")
    public ResponseEntity<SuccessResponse<KaragirWorkDto>> createInternal(
            @Valid @RequestBody KaragirWorkDto dto) {

        KaragirWorkDto data = service.createFromOrder(dto);

        return ResponseBuilder.success(
                HttpStatus.CREATED,
                "Karigar work created successfully ✅",
                data
        );
    }

    // =========================
    // ✅ UPDATE RETURN
    // =========================
    @PutMapping("/{id}/return")
    public ResponseEntity<SuccessResponse<KaragirWorkDto>> updateReturn(
            @PathVariable Long id,
            @RequestBody KaragirWorkDto dto) {

        KaragirWorkDto data = service.updateReturn(id, dto);

        return ResponseBuilder.success(
                HttpStatus.OK,
                "Work return updated successfully ✅",
                data
        );
    }

    // =========================
    // ✅ GET ALL WORK
    // =========================
    @GetMapping
    public ResponseEntity<SuccessResponse<List<KaragirWorkDto>>> getAllWork() {

        List<KaragirWorkDto> data = service.getAllWork();

        return ResponseBuilder.success(
                HttpStatus.OK,
                "All work fetched successfully ✅",
                data
        );
    }

    // =========================
    // ✅ GET BY ID
    // =========================
    @GetMapping("/{id}")
    public ResponseEntity<SuccessResponse<KaragirWorkDto>> getWorkById(@PathVariable Long id) {

        KaragirWorkDto data = service.getWorkById(id);

        return ResponseBuilder.success(
                HttpStatus.OK,
                "Work fetched successfully ✅",
                data
        );
    }

    // =========================
    // ✅ DELETE
    // =========================
    @DeleteMapping("/{id}")
    public ResponseEntity<SuccessResponse<String>> deleteWork(@PathVariable Long id) {

        service.deleteWork(id);

        return ResponseBuilder.success(
                HttpStatus.OK,
                "Work deleted successfully with id: " + id,
                null
        );
    }

    // =========================
    // ✅ LEDGER (IMPORTANT BUSINESS API)
    // =========================
    @GetMapping("/ledger/{karagirId}")
    public ResponseEntity<SuccessResponse<Map<String, Double>>> getLedger(
            @PathVariable Long karagirId) {

        Map<String, Double> data = service.getLedger(karagirId);

        return ResponseBuilder.success(
                HttpStatus.OK,
                "Karigar ledger fetched successfully ✅",
                data
        );
    }
}