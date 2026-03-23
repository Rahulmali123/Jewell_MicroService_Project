package com.jewell.service.impl;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jewell.dto.ProductDto;
import com.jewell.entity.Product;
import com.jewell.exception.ResourceNotFoundException;
import com.jewell.repo.ProductRepository;
import com.jewell.service.ProductService;

@Service
public class ProductServiceImpl implements ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ModelMapper modelMapper;

    // ✅ COMMON METHOD (BEST PRACTICE)
    private Product findProductOrThrow(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product not found with id: " + id));
    }

    // ✅ CREATE
    @Override
    @Transactional
    public ProductDto createProduct(ProductDto productDto) {

        Product product = modelMapper.map(productDto, Product.class);

        // KG → grams
        if (productDto.getWeight() != null) {
            product.setWeight(productDto.getWeight() * 1000);
        }

        product.setId(null);

        Product saved = productRepository.save(product);

        // grams → KG (response)
        ProductDto response = modelMapper.map(saved, ProductDto.class);
        response.setWeight(saved.getWeight() / 1000);

        return response;
    }

    // ✅ UPDATE
    @Override
    @Transactional
    public ProductDto updateProduct(Long id, ProductDto productDto) {

        Product product = findProductOrThrow(id);

        product.setName(productDto.getName());
        product.setCategory(productDto.getCategory());
        product.setPrice(productDto.getPrice());

        if (productDto.getWeight() != null) {
            product.setWeight(productDto.getWeight() * 1000);
        }

        product.setMaterial(productDto.getMaterial());

        Product updated = productRepository.save(product);

        ProductDto response = modelMapper.map(updated, ProductDto.class);
        response.setWeight(updated.getWeight() / 1000);

        return response;
    }

    // ✅ GET BY ID
    @Override
    public ProductDto getProductById(Long id) {

        Product product = findProductOrThrow(id);

        ProductDto dto = modelMapper.map(product, ProductDto.class);
        dto.setWeight(product.getWeight() / 1000);

        return dto;
    }

    // ✅ GET ALL
    @Override
    public Page<ProductDto> getAllProducts(int page, int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());

        Page<Product> products = productRepository.findAll(pageable);

        return products.map(p -> {
            ProductDto dto = modelMapper.map(p, ProductDto.class);
            dto.setWeight(p.getWeight() / 1000);
            return dto;
        });
    }

    // ✅ DELETE
    @Override
    @Transactional
    public void deleteProduct(Long id) {

        Product product = findProductOrThrow(id);
        productRepository.delete(product);
    }
}