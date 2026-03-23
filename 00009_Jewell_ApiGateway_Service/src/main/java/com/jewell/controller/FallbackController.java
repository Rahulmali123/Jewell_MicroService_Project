package com.jewell.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class FallbackController
{

    @GetMapping("/fallback/customer")
    public String customerFallback() {
        return "Customer Service is down";
    }

    @GetMapping("/fallback/product")
    public String productFallback() {
        return "Product Service is down";
    }

    @GetMapping("/fallback/order")
    public String orderFallback() {
        return "Order Service is down";
    }

    @GetMapping("/fallback/karigar")
    public String karigarFallback() {
        return "Karigar Service is down";
    }

    @GetMapping("/fallback/work")
    public String workFallback() {
        return "Work Service is down";
    }

    @GetMapping("/fallback/inventory")
    public String inventoryFallback() {
        return "Inventory Service is down";
    }

    @GetMapping("/fallback/auth")
    public String authFallback() {
        return "Auth Service is down";
    }
}