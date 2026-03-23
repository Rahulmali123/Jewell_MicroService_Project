package com.jewell.service;

import org.springframework.data.domain.Page;

import com.jewell.dto.InventoryDto;
import com.jewell.entity.Inventory;

public interface InventoryService {

    InventoryDto createInventory(InventoryDto inventoryDto);

    InventoryDto updateInventory(Long id, InventoryDto inventoryDto);

    InventoryDto getInventoryById(Long id);

    Page<InventoryDto> getAllInventory(int page, int size);

    void deleteInventory(Long id);
    
    public Inventory getInventoryEntityByProductId(Long productId);
    
    public Inventory saveInventoryEntity(Inventory inventory);
    
    void reduceInventory(Long productId, Integer quantity);
}