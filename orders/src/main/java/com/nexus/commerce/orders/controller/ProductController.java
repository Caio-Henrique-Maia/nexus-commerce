package com.nexus.commerce.orders.controller;

import com.nexus.commerce.orders.dto.ProductRequest;
import com.nexus.commerce.orders.services.ProductService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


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

    @PutMapping("/{id}/stock")
    public ResponseEntity<Void> addStock(@PathVariable Long id, @RequestParam @Positive(message = "The amount to be added must be positive") Integer valueToAdd) {
        productService.addStock(id, valueToAdd);
        return ResponseEntity.accepted().build();
    }
}
