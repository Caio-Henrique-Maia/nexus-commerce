package com.nexus.commerce.payments.services;

import com.nexus.commerce.payments.domain.entity.Payment;
import com.nexus.commerce.payments.domain.entity.PaymentAttempt;
import com.nexus.commerce.payments.domain.enums.PaymentAttemptStatus;
import com.nexus.commerce.payments.domain.enums.PaymentStatus;
import com.nexus.commerce.payments.dto.PaymentGatewayRequest;
import com.nexus.commerce.payments.dto.PaymentGatewayResponse;
import com.nexus.commerce.payments.dto.PaymentOrderRequest;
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
        attempt.setIdempotencyKey(UUID.randomUUID());

        attemptRepository.save(attempt);

        if (response.paymentAttemptStatus() == PaymentAttemptStatus.SUCCEEDED) {
            payment.setPaymentStatus(PaymentStatus.CONFIRMED);
        } else if (response.paymentAttemptStatus() == PaymentAttemptStatus.FAILED) {
            payment.setPaymentStatus(PaymentStatus.PENDING);
        } else {
            payment.setPaymentStatus(PaymentStatus.UNKNOW);
        }

        payment.setPaymentMethod(request.paymentMethod());
        payment.setPaidAmount(request.amount());

        repository.save(payment);

        producer.publishPaymentOrder(new PaymentOrderResponse(payment.getOrderId(), request.amount(), payment.getPaymentStatus()));

        return response;
    }


}
