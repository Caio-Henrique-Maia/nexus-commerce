package com.nexus.commerce.payments.controller;

import com.nexus.commerce.payments.domain.enums.PaymentAttemptStatus;
import com.nexus.commerce.payments.dto.PaymentGatewayRequest;
import com.nexus.commerce.payments.dto.PaymentGatewayResponse;
import com.nexus.commerce.payments.gateway.GatewayMode;
import com.nexus.commerce.payments.gateway.PaymentGateway;
import com.nexus.commerce.payments.services.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService service;
    private final PaymentGateway paymentGateway;

    @PutMapping("/gateway/mode")
    public ResponseEntity<GatewayMode> setMode(@RequestParam GatewayMode mode) {
        paymentGateway.setGatewayMode(mode);
        return ResponseEntity.ok(paymentGateway.getGatewayMode());
    }

    @PostMapping("/attempt")
    public ResponseEntity<PaymentGatewayResponse> savePaymentAttempt(@RequestBody @Valid PaymentGatewayRequest dto) {
        PaymentGatewayResponse response = service.savePaymentAttempt(dto, false, null);

        if (response.paymentAttemptStatus() == PaymentAttemptStatus.SUCCEEDED) {
            return ResponseEntity.ok(response);
        } else if (response.paymentAttemptStatus() == PaymentAttemptStatus.FAILED) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST.value()).body(response);
        } else {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR.value()).body(response);
        }
    }

    @PostMapping("/attempt/retry")
    public ResponseEntity<PaymentGatewayResponse> retryAttempt(@RequestParam UUID attemptKey) {
        PaymentGatewayResponse response = service.retryAttempt(attemptKey);

        if (response.paymentAttemptStatus() == PaymentAttemptStatus.SUCCEEDED) {
            return ResponseEntity.ok(response);
        } else if (response.paymentAttemptStatus() == PaymentAttemptStatus.FAILED) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST.value()).body(response);
        } else {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR.value()).body(response);
        }
    }

}
