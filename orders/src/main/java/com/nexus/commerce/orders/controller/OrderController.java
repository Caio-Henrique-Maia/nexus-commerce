package com.nexus.commerce.orders.controller;

import com.nexus.commerce.orders.dto.OrderRequest;
import com.nexus.commerce.orders.dto.PaymentOrderRequest;
import com.nexus.commerce.orders.services.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    @PostMapping()
    public ResponseEntity<Void> saveOrder(@RequestBody List<@Valid OrderRequest> dto) {
        orderService.saveOrder(dto);
        return ResponseEntity.accepted().build();
    }

    @PostMapping("/test")
    public ResponseEntity<Void> testIdempotency(@RequestBody PaymentOrderRequest dto) {
        orderService.testIdempotency(dto);
        return ResponseEntity.accepted().build();
    }
}
