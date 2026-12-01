package com.nexus.orders.services;

import com.nexus.orders.domain.entity.Product;
import com.nexus.orders.dto.ProductRequest;
import com.nexus.orders.exception.ResourceNotFoundException;
import com.nexus.orders.mappers.ProductMapper;
import com.nexus.orders.repositories.ProductRepository;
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
