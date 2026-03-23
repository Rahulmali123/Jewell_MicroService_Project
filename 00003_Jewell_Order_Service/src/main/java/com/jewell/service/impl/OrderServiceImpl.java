package com.jewell.service.impl;

import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jewell.dto.ApiResponse;
import com.jewell.dto.CustomerDto;
import com.jewell.dto.KaragirWorkDto;
import com.jewell.dto.KarigarServiceDto;
import com.jewell.dto.OrderDto;
import com.jewell.dto.ProductDto;
import com.jewell.entity.Order;
import com.jewell.exception.BadRequestException;
import com.jewell.exception.ExternalServiceException;
import com.jewell.exception.ResourceNotFoundException;
import com.jewell.feign.CustomerClient;
import com.jewell.feign.InventoryClient;
import com.jewell.feign.KaragirWorkClient;
import com.jewell.feign.KarigarClient;
import com.jewell.feign.ProductClient;
import com.jewell.repo.OrderRepository;
import com.jewell.service.OrderService;
import com.lowagie.text.Document;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;

import feign.FeignException;

@Service
public class OrderServiceImpl implements OrderService {

    @Autowired private OrderRepository repo;
    @Autowired private ModelMapper mapper;

    @Autowired private CustomerClient customerClient;
    @Autowired private ProductClient productClient;
    @Autowired private KarigarClient karigarClient;
    @Autowired private KaragirWorkClient workClient;
    @Autowired private InventoryClient inventoryClient;

    // =========================
    // HELPER
    // =========================
    private Order findOrThrow(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Order not found with id: " + id));
    }

    private double safe(Double val) {
        return val != null ? val : 0.0;
    }

    // =========================
    // CREATE ORDER
    // =========================
    @Override
    @Transactional
    public OrderDto createOrder(OrderDto dto) {

        if (dto.getProductId() == null || dto.getQuantity() == null)
            throw new BadRequestException("ProductId and Quantity are required");

        // REDUCE INVENTORY
        try {
            inventoryClient.reduceInventory(dto.getProductId(), dto.getQuantity());
        } catch (FeignException ex) {
            throw new ExternalServiceException("Inventory service failed");
        }

        // CREATE ORDER ENTITY
        Order order = new Order();
        order.setProductId(dto.getProductId());
        order.setCustomerId(dto.getCustomerId());
        order.setKarigarId(dto.getKarigarId());
        order.setQuantity(dto.getQuantity());
        order.setReturnWeight(0.0);
        order.setWastage(0.0);
        order.setLabourCharge(safe(dto.getLabourCharge()));
        order.setGst(safe(dto.getGst()));
        order.setDiscount(safe(dto.getDiscount()));
        order.setInvoiceNumber("INV-" + UUID.randomUUID().toString().substring(0, 8));

        // SAVE ORDER FIRST
        Order saved = repo.save(order);

        // FETCH AND SET NAMES + PRODUCT INFO
        setNames(saved);

        // CALCULATE TOTAL AMOUNT
        calculateTotal(saved);

        // UPDATE ORDER
        repo.save(saved);

        // CREATE KARIGAR WORK (NON-BLOCKING)
        try {
            createWork(saved);
        } catch (ExternalServiceException ex) {
            System.err.println("⚠️ Karagir Work service failed for order " + saved.getId() + ": " + ex.getMessage());
        }

        return mapper.map(saved, OrderDto.class);
    }

    // =========================
    // UPDATE AFTER WORK
    // =========================
    @Override
    @Transactional
    public void updateAfterWork(Long orderId, Map<String, Object> req) {
        Order order = findOrThrow(orderId);

        double returnWeight = req.get("returnWeight") != null
                ? Double.parseDouble(req.get("returnWeight").toString())
                : 0.0;

        order.setReturnWeight(returnWeight);
        order.setWastage(order.getOriginalGoldWeight() - returnWeight);
        order.setTotalGoldWeight(returnWeight);

        calculateTotal(order);
        repo.save(order);
    }

    // =========================
    // GET METHODS
    // =========================
    @Override
    public OrderDto getOrderById(Long id) {
        Order order = findOrThrow(id);
        setNames(order);
        return mapper.map(order, OrderDto.class);
    }

    @Override
    public List<OrderDto> getAllOrders() {
        return repo.findAll().stream().map(order -> {
            setNames(order);
            return mapper.map(order, OrderDto.class);
        }).toList();
    }

    // =========================
    // UPDATE ORDER
    // =========================
    @Override
    @Transactional
    public OrderDto updateOrder(Long id, OrderDto dto) {
        Order order = findOrThrow(id);

        if (dto.getQuantity() != null) order.setQuantity(dto.getQuantity());
        if (dto.getLabourCharge() != null) order.setLabourCharge(dto.getLabourCharge());
        if (dto.getGst() != null) order.setGst(dto.getGst());
        if (dto.getDiscount() != null) order.setDiscount(dto.getDiscount());

        calculateTotal(order);
        return mapper.map(repo.save(order), OrderDto.class);
    }

    // =========================
    // DELETE ORDER
    // =========================
    @Override
    @Transactional
    public void deleteOrder(Long id) {
        repo.delete(findOrThrow(id));
    }

    // =========================
    // PDF GENERATION
    // =========================
    @Override
    public byte[] generateInvoicePdf(Long id) {
        Order order = findOrThrow(id);
        setNames(order);

        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document doc = new Document();
            PdfWriter.getInstance(doc, out);
            doc.open();

            doc.add(new Paragraph("INVOICE"));
            doc.add(new Paragraph("Customer: " + order.getCustomerName()));
            doc.add(new Paragraph("Product: " + order.getProductName()));
            doc.add(new Paragraph("Total: " + order.getTotalAmount()));

            doc.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new ExternalServiceException("PDF generation failed");
        }
    }

    // =========================
    // HELPER METHODS
    // =========================
    private void setNames(Order order) {
        // CUSTOMER
        try {
            ApiResponse<CustomerDto> cResp = customerClient.getCustomerById(order.getCustomerId());
            CustomerDto c = cResp.getData();
            order.setCustomerName(c != null ? c.getName() : "Unknown Customer");
        } catch (FeignException ignored) {
            order.setCustomerName("Unknown Customer");
        }

        // PRODUCT
        try {
            ApiResponse<ProductDto> pResp = productClient.getProductById(order.getProductId());
            ProductDto p = pResp.getData();
            order.setProductName(p != null ? p.getName() : "Unknown Product");

            if (p != null) {
                order.setGoldRate(p.getPrice());
                double weightInGrams = p.getWeight() * 1000; // Convert kg → grams
                order.setIssueWeight(weightInGrams);
                order.setOriginalGoldWeight(weightInGrams * order.getQuantity());
                order.setTotalGoldWeight(weightInGrams * order.getQuantity());
            }
        } catch (FeignException ignored) {
            order.setProductName("Unknown Product");
        }

        // KARIGAR
        try {
            ApiResponse<KarigarServiceDto> kResp = karigarClient.getKarigarById(order.getKarigarId());
            KarigarServiceDto k = kResp.getData();
            order.setKarigarName(k != null ? k.getName() : "Unknown Karigar");
        } catch (FeignException ignored) {
            order.setKarigarName("Unknown Karigar");
        }
    }

    private void createWork(Order order) {
        KaragirWorkDto dto = new KaragirWorkDto();
        dto.setKaragirId(order.getKarigarId());
        dto.setOrderId(order.getId());
        dto.setIssueWeight(order.getTotalGoldWeight());
        dto.setLabourCharge(order.getLabourCharge());
        dto.setIssueDate(LocalDate.now());

        try {
            workClient.createWork(dto);
        } catch (FeignException ex) {
            throw new ExternalServiceException("Karagir Work service failed");
        }
    }

    private void calculateTotal(Order o) {
        double gold = safe(o.getTotalGoldWeight()) * safe(o.getGoldRate());
        double total = gold + safe(o.getLabourCharge());
        total += total * safe(o.getGst()) / 100;
        total -= safe(o.getDiscount());
        o.setTotalAmount(total);
    }
}