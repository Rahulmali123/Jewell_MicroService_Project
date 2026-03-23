package com.jewell.feign;


import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.jewell.dto.ApiResponse;
import com.jewell.dto.CustomerDto;

@FeignClient(name = "CUSTOMER-SERVICE", url = "http://localhost:8081")
public interface CustomerClient {

    @GetMapping("/api/customers/{id}")
    ApiResponse<CustomerDto> getCustomerById(@PathVariable Long id);
}