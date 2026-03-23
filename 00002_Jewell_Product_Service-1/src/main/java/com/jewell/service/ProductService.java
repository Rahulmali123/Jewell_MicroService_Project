package com.jewell.service;

import org.springframework.data.domain.Page;

import com.jewell.dto.ProductDto;

public interface ProductService {

    // Create a new product
    ProductDto createProduct(ProductDto productDto);

    // Update an existing product by ID
    ProductDto updateProduct(Long id, ProductDto productDto);

    // Fetch a product by ID
    ProductDto getProductById(Long id);

    // Fetch all products with pagination
    Page<ProductDto> getAllProducts(int page, int size);

    // Delete a product by ID
    void deleteProduct(Long id);
    
}
