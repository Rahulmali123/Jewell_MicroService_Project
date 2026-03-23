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

import com.jewell.dto.ProductDto;
import com.jewell.response.ResponseBuilder;
import com.jewell.response.SuccessResponse;
import com.jewell.service.ProductService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    @Autowired
    private ProductService productService;

    // =========================
    // ✅ CREATE PRODUCT
    // =========================
    @PostMapping
    public ResponseEntity<SuccessResponse<ProductDto>> createProduct(
            @Valid @RequestBody ProductDto productDto) {

        ProductDto created = productService.createProduct(productDto);

        return ResponseBuilder.success(
                HttpStatus.CREATED,
                "Product created successfully ✅",
                created
        );
    }

    // =========================
    // ✅ UPDATE PRODUCT
    // =========================
    @PutMapping("/{id}")
    public ResponseEntity<SuccessResponse<ProductDto>> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductDto productDto) {

        ProductDto updated = productService.updateProduct(id, productDto);

        return ResponseBuilder.success(
                HttpStatus.OK,
                "Product updated successfully ✅",
                updated
        );
    }

    // =========================
    // ✅ GET PRODUCT BY ID
    // =========================
    @GetMapping("/{id}")
    public ResponseEntity<SuccessResponse<ProductDto>> getProductById(@PathVariable Long id) {

        ProductDto product = productService.getProductById(id);

        return ResponseBuilder.success(
                HttpStatus.OK,
                "Product fetched successfully ✅",
                product
        );
    }

    // =========================
    // ✅ GET ALL PRODUCTS (PAGINATION)
    // =========================
    @GetMapping
    public ResponseEntity<SuccessResponse<Page<ProductDto>>> getAllProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Page<ProductDto> products = productService.getAllProducts(page, size);

        return ResponseBuilder.success(
                HttpStatus.OK,
                "Products fetched successfully ✅",
                products
        );
    }

    // =========================
    // ✅ DELETE PRODUCT
    // =========================
    @DeleteMapping("/{id}")
    public ResponseEntity<SuccessResponse<String>> deleteProduct(@PathVariable Long id) {

        productService.deleteProduct(id);

        return ResponseBuilder.success(
                HttpStatus.OK,
                "Product deleted successfully with id: " + id,
                null
        );
    }
}