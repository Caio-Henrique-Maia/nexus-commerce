package com.nexus.commerce.services;

import com.nexus.commerce.domain.entity.Product;
import com.nexus.commerce.dto.ProductRequest;
import com.nexus.commerce.exception.ResourceNotFoundException;
import com.nexus.commerce.mappers.ProductMapper;
import com.nexus.commerce.repositories.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Slf4j
@RequiredArgsConstructor
@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;

    public Product findByIdOrThrow(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
    }

    public boolean productAvailable(Long productId, Integer requestQuantity) {
        Product prod = findByIdOrThrow(productId);
        if (prod.getPrice() == null || prod.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }
        return prod.getStockQuantity() != null && prod.getStockQuantity() >= requestQuantity;
    }

    public void saveProduct(ProductRequest dto) {
        productRepository.save(productMapper.toEntity(dto));
    }

}
