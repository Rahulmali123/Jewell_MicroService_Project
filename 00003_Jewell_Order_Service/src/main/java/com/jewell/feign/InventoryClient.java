package com.jewell.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "INVENTORY-SERVICE")
public interface InventoryClient 
{
    
    @PutMapping("/api/inventory/{productId}/reduce")
    String reduceInventory(
            @PathVariable("productId") Long productId,
            @RequestParam("quantity") Integer quantity
    );
}