package com.jewell.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InventoryDto {

    private Long id;

    private Long productId; // Link to Product
    
    private String productName;   // ✅ ADD

    private Integer quantity;
}
