package com.jewell.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.jewell.dto.ApiResponse;
import com.jewell.dto.ProductDto;

@FeignClient(name = "PRODUCT-SERVICE", url = "http://localhost:8082")
public interface ProductClient {

    @GetMapping("/api/products/{id}")
    ApiResponse<ProductDto> getProductById(@PathVariable Long id);
}