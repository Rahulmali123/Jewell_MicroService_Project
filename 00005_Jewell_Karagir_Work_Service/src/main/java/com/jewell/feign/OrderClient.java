package com.jewell.feign;

import java.util.Map;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "ORDER-SERVICE", url = "http://localhost:8083")
public interface OrderClient {

    @PutMapping("/api/orders/{orderId}/update-after-work")
    void updateOrderAfterReturn(
            @PathVariable("orderId") Long orderId,
            @RequestBody Map<String, Object> payload);
}