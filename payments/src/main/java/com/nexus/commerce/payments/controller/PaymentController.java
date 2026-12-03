package com.nexus.commerce.payments.controller;

import com.nexus.commerce.payments.dto.PaymentGatewayRequest;
import com.nexus.commerce.payments.dto.PaymentGatewayResponse;
import com.nexus.commerce.payments.services.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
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


    @PostMapping("/attempt")
    public ResponseEntity<PaymentGatewayResponse> savePaymentAttempt(@RequestBody @Valid PaymentGatewayRequest dto){
        return ResponseEntity.ok(service.savePaymentAttempt(dto));
    }

}
