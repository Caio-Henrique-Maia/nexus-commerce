package com.nexus.commerce.payments.services;

import com.nexus.commerce.payments.domain.entity.Payment;
import com.nexus.commerce.payments.domain.entity.PaymentAttempt;
import com.nexus.commerce.payments.domain.enums.PaymentAttemptStatus;
import com.nexus.commerce.payments.domain.enums.PaymentMethod;
import com.nexus.commerce.payments.domain.enums.PaymentStatus;
import com.nexus.commerce.payments.dto.PaymentGatewayRequest;
import com.nexus.commerce.payments.dto.PaymentGatewayResponse;
import com.nexus.commerce.payments.dto.PaymentOrderResponse;
import com.nexus.commerce.payments.exceptions.ResourceNotFoundException;
import com.nexus.commerce.payments.gateway.SimulatedPaymentGateway;
import com.nexus.commerce.payments.repositories.PaymentAttemptRepository;
import com.nexus.commerce.payments.repositories.PaymentRepository;
import com.nexus.commerce.payments.producers.PaymentOrderProducer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Slf4j
@RequiredArgsConstructor
@Service
public class PaymentService {

    private final PaymentRepository repository;
    private final PaymentOrderProducer producer;
    private final PaymentAttemptRepository attemptRepository;
    private final SimulatedPaymentGateway gateway;

    private Payment findByOrderId(Long orderId) {
        return repository.findByOrderId(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
    }

    private PaymentAttempt findAttemptByIdempotenceKey(UUID key) {
        return attemptRepository.findByIdempotencyKey(key)
                .orElseThrow(() -> new ResourceNotFoundException("No attempt found for the informed key"));
    }


    @Transactional
    public PaymentGatewayResponse savePaymentAttempt(PaymentGatewayRequest request) {
        Payment payment = findByOrderId(request.orderId());

        if (payment.getPaymentStatus() == PaymentStatus.CONFIRMED) {
            throw new IllegalStateException("Payment already confirmed");
        }

        if (payment.getPaymentStatus() == PaymentStatus.CANCELLED) {
            throw new IllegalStateException("This payment has been cancelled");
        }

        PaymentGatewayResponse response = gateway.simulate(request);

        PaymentAttempt attempt = new PaymentAttempt();
        attempt.setPayment(payment);
        attempt.setPaymentAttemptStatus(response.paymentAttemptStatus());
        attempt.setGatewayTransactionId(response.transactionId());
        attempt.setFailureReason(response.failureReason());
        attempt.setIdempotencyKey(response.paymentAttemptKey());

        attemptRepository.save(attempt);

        if (response.paymentAttemptStatus() == PaymentAttemptStatus.SUCCEEDED) {
            payment.setPaymentStatus(PaymentStatus.CONFIRMED);
            payment.setPaymentMethod(request.paymentMethod());
            payment.setPaidAmount(request.amount());
        } else if (response.paymentAttemptStatus() == PaymentAttemptStatus.FAILED) {
            payment.setPaymentStatus(PaymentStatus.PENDING);
        } else {
            payment.setPaymentStatus(PaymentStatus.UNKNOW);
        }


        repository.save(payment);

        producer.publishPaymentOrder(new PaymentOrderResponse(payment.getOrderId(), request.amount(), payment.getPaymentStatus()));

        return response;
    }

    public PaymentGatewayResponse retryAttempt(UUID attemptKey) {
        PaymentAttempt attempt = findAttemptByIdempotenceKey(attemptKey);

        if (attempt.getPaymentAttemptStatus() == PaymentAttemptStatus.SUCCEEDED) {
            throw new IllegalStateException("This attempt already been succeed, and can not be tried again");
        } else if (attempt.getPaymentAttemptStatus() == PaymentAttemptStatus.FAILED) {
            throw new IllegalStateException("This attempt has failed, please try another one");
        }

        Long orderId = attempt.getPayment().getOrderId();
        BigDecimal amount = attempt.getAmountAttempted();
        PaymentMethod method = attempt.getPaymentMethod();

        if (amount == null || amount.compareTo(BigDecimal.ZERO) == 0) {
            throw new IllegalStateException("This attempt was made with a invalid amount and cannot be tried again");
        }

        if (method == null) {
            throw new IllegalStateException("This attempt made with a invalid payment method, and cannot be tried again");
        }

        return savePaymentAttempt(new PaymentGatewayRequest(orderId, amount, method));
    }
}
