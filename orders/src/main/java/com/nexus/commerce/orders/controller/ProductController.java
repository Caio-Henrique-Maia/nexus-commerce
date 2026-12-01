package com.nexus.commerce.orders.controller;

import com.nexus.commerce.orders.dto.ProductRequest;
import com.nexus.commerce.orders.services.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RequiredArgsConstructor
@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    @PostMapping()
    public ResponseEntity<Void> saveProduct(@RequestBody @Valid ProductRequest dto) {
        productService.saveProduct(dto);
        return ResponseEntity.accepted().build();
    }
}
