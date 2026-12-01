package com.nexus.commerce.payments.controller;

import com.nexus.commerce.payments.dto.PaymentRequest;
import com.nexus.commerce.payments.services.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService service;

    @PostMapping()
    public ResponseEntity<Void> save(@RequestBody @Valid PaymentRequest dto) {
        service.save(dto);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

}
