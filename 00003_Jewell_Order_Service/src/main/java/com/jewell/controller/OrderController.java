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

import com.jewell.dto.OrderDto;
import com.jewell.response.ResponseBuilder;
import com.jewell.response.SuccessResponse;
import com.jewell.service.OrderService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderService service;

    // =========================
    // ✅ CREATE ORDER
    // =========================
    @PostMapping
    public ResponseEntity<SuccessResponse<OrderDto>> create(
            @Valid @RequestBody OrderDto dto) {

        OrderDto data = service.createOrder(dto);

        return ResponseBuilder.success(
                HttpStatus.CREATED,
                "Order created successfully ✅",
                data
        );
    }

    // =========================
    // ✅ GET ALL ORDERS
    // =========================
    @GetMapping
    public ResponseEntity<SuccessResponse<List<OrderDto>>> getAll() {

        List<OrderDto> data = service.getAllOrders();

        return ResponseBuilder.success(
                HttpStatus.OK,
                "Orders fetched successfully ✅",
                data
        );
    }

    // =========================
    // ✅ GET ORDER BY ID
    // =========================
    @GetMapping("/{id}")
    public ResponseEntity<SuccessResponse<OrderDto>> getById(@PathVariable Long id) {

        OrderDto data = service.getOrderById(id);

        return ResponseBuilder.success(
                HttpStatus.OK,
                "Order fetched successfully ✅",
                data
        );
    }

    // =========================
    // ✅ UPDATE ORDER
    // =========================
    @PutMapping("/{id}")
    public ResponseEntity<SuccessResponse<OrderDto>> update(
            @PathVariable Long id,
            @RequestBody OrderDto dto) {

        OrderDto data = service.updateOrder(id, dto);

        return ResponseBuilder.success(
                HttpStatus.OK,
                "Order updated successfully ✅",
                data
        );
    }

    // =========================
    // ✅ DELETE ORDER
    // =========================
    @DeleteMapping("/{id}")
    public ResponseEntity<SuccessResponse<String>> delete(@PathVariable Long id) {

        service.deleteOrder(id);

        return ResponseBuilder.success(
                HttpStatus.OK,
                "Order deleted successfully ✅",
                null
        );
    }

    // =========================
    // 🔥 WORK SYNC (Karigar Return)
    // =========================
    @PutMapping("/{id}/update-after-work")
    public ResponseEntity<SuccessResponse<String>> updateAfterWork(
            @PathVariable Long id,
            @RequestBody Map<String, Object> payload) {

        service.updateAfterWork(id, payload);

        return ResponseBuilder.success(
                HttpStatus.OK,
                "Order synced after work return ✅",
                null
        );
    }

    // =========================
    // 📄 INVOICE PDF (NO WRAPPER ❗)
    // =========================
    @GetMapping("/{id}/invoice")
    public ResponseEntity<byte[]> invoice(@PathVariable Long id) {

        return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=invoice_" + id + ".pdf")
                .header("Content-Type", "application/pdf")
                .body(service.generateInvoicePdf(id));
    }
}