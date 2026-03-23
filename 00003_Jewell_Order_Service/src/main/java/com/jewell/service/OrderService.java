package com.jewell.service;

import java.util.List;
import java.util.Map;

import com.jewell.dto.OrderDto;

public interface OrderService {

    OrderDto createOrder(OrderDto dto);

    OrderDto getOrderById(Long id);

    List<OrderDto> getAllOrders();

    OrderDto updateOrder(Long id, OrderDto dto);

    void deleteOrder(Long id);

    // 🔥 ADD THIS METHOD (IMPORTANT)
    void updateAfterWork(Long orderId, Map<String, Object> request);

    // 🔥 GENERATE PDF INVOICE
    byte[] generateInvoicePdf(Long orderId);
}