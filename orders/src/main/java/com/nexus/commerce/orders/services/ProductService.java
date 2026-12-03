package com.nexus.commerce.orders.services;

import com.nexus.commerce.orders.domain.entity.Product;
import com.nexus.commerce.orders.dto.ProductRequest;
import com.nexus.commerce.orders.exception.ResourceNotFoundException;
import com.nexus.commerce.orders.mappers.ProductMapper;
import com.nexus.commerce.orders.repositories.ProductRepository;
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
        Product product = productMapper.toEntity(dto);
        if (dto.stockQuantity() == null) {
            product.setStockQuantity(0);
        }
        productRepository.save(product);
    }

    public void addStock(Long productId, Integer valueToAdd) {
        Product prod = findByIdOrThrow(productId);
        prod.setStockQuantity(prod.getStockQuantity() + valueToAdd);
        productRepository.save(prod);
    }

}
