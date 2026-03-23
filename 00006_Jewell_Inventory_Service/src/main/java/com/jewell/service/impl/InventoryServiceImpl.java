package com.jewell.service.impl;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.jewell.dto.InventoryDto;
import com.jewell.dto.ProductDto;
import com.jewell.entity.Inventory;
import com.jewell.exception.BadRequestException;
import com.jewell.exception.ExternalServiceException;
import com.jewell.exception.ResourceNotFoundException;
import com.jewell.feign.ProductClient;
import com.jewell.feign.dto.ProductResponse;
import com.jewell.repo.InventoryRepository;
import com.jewell.service.InventoryService;

import feign.FeignException;
import jakarta.annotation.PostConstruct;

@Service
public class InventoryServiceImpl implements InventoryService {

    @Autowired
    private InventoryRepository repo;

    @Autowired
    private ModelMapper mapper;

    @Autowired
    private ProductClient productClient;

    // =========================
    // MODEL MAPPER CONFIG
    // =========================
    @PostConstruct
    public void init() {
        mapper.typeMap(Inventory.class, InventoryDto.class)
            .addMappings(map -> {
                map.map(Inventory::getId, InventoryDto::setId);
                map.map(Inventory::getProductId, InventoryDto::setProductId);
                map.map(Inventory::getProductName, InventoryDto::setProductName);
                map.map(Inventory::getQuantity, InventoryDto::setQuantity);
            });
    }

    // =========================
    // HELPER: Find inventory by ID
    // =========================
    private Inventory findOrThrow(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Inventory not found with id: " + id));
    }

    // =========================
    // HELPER: Fetch Product from Product Service (fixed wrapper)
    // =========================
    private ProductDto fetchProduct(Long productId) {
        try {
            ProductResponse response = productClient.getProductById(productId);
            if (response == null || response.getData() == null) {
                throw new ResourceNotFoundException("Product not found with id: " + productId);
            }
            return response.getData();
        } catch (FeignException ex) {
            throw new ExternalServiceException("Product service failed: " + ex.getMessage());
        }
    }

    // =========================
    // CREATE INVENTORY
    // =========================
    @Override
    public InventoryDto createInventory(InventoryDto dto) {

        if (dto.getProductId() == null)
            throw new BadRequestException("Product ID is required");

        // Check if inventory already exists
        repo.findByProductId(dto.getProductId())
            .ifPresent(inv -> {
                throw new BadRequestException(
                    "Inventory already exists for productId: " + dto.getProductId());
            });

        ProductDto product = fetchProduct(dto.getProductId());

        Inventory inventory = new Inventory();
        inventory.setProductId(product.getId());
        inventory.setProductName(product.getName());
        inventory.setQuantity(dto.getQuantity() != null ? dto.getQuantity() : 0);

        Inventory saved = repo.save(inventory);

        InventoryDto response = mapper.map(saved, InventoryDto.class);
        response.setProductId(saved.getProductId());
        response.setProductName(saved.getProductName());

        return response;
    }

    // =========================
    // UPDATE INVENTORY
    // =========================
    @Override
    public InventoryDto updateInventory(Long id, InventoryDto dto) {

        Inventory inventory = findOrThrow(id);

        if (dto.getProductId() != null) {
            ProductDto product = fetchProduct(dto.getProductId());
            inventory.setProductId(product.getId());
            inventory.setProductName(product.getName());
        }

        if (dto.getQuantity() != null)
            inventory.setQuantity(dto.getQuantity());

        Inventory saved = repo.save(inventory);

        InventoryDto response = mapper.map(saved, InventoryDto.class);
        response.setProductId(saved.getProductId());
        response.setProductName(saved.getProductName());

        return response;
    }

    // =========================
    // GET INVENTORY BY ID
    // =========================
    @Override
    public InventoryDto getInventoryById(Long id) {
        Inventory inventory = findOrThrow(id);
        InventoryDto dto = mapper.map(inventory, InventoryDto.class);
        dto.setProductId(inventory.getProductId());
        dto.setProductName(inventory.getProductName());
        return dto;
    }

    // =========================
    // GET ALL INVENTORY (PAGINATION)
    // =========================
    @Override
    public Page<InventoryDto> getAllInventory(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
        return repo.findAll(pageable)
                .map(inv -> {
                    InventoryDto dto = mapper.map(inv, InventoryDto.class);
                    dto.setProductId(inv.getProductId());
                    dto.setProductName(inv.getProductName());
                    return dto;
                });
    }

    // =========================
    // DELETE INVENTORY
    // =========================
    @Override
    public void deleteInventory(Long id) {
        repo.delete(findOrThrow(id));
    }

    // =========================
    // GET ENTITY BY PRODUCT ID
    // =========================
    @Override
    public Inventory getInventoryEntityByProductId(Long productId) {
        return repo.findByProductId(productId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Inventory not found for productId: " + productId));
    }

    // =========================
    // SAVE ENTITY
    // =========================
    @Override
    public Inventory saveInventoryEntity(Inventory inventory) {
        return repo.save(inventory);
    }

    // =========================
    // REDUCE INVENTORY
    // =========================
    @Override
    public void reduceInventory(Long productId, Integer quantity) {

        if (quantity == null || quantity <= 0)
            throw new BadRequestException("Quantity must be greater than 0");

        Inventory inventory = getInventoryEntityByProductId(productId);

        if (inventory.getQuantity() < quantity)
            throw new BadRequestException("Not enough stock");

        inventory.setQuantity(inventory.getQuantity() - quantity);
        repo.save(inventory);
    }
}