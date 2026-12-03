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
import com.nexus.commerce.payments.gateway.GatewayMode;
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

    private BigDecimal calculateMissingAmount(Payment payment) {
        return payment.getOrderTotalAmount().subtract(payment.getPaidAmount());
    }

    private boolean requestValueTooHigh(Payment payment, BigDecimal requestValue) {
        return requestValue.compareTo(calculateMissingAmount(payment)) > 0;
    }

    private void validatePayment(Payment payment, BigDecimal amount) {
        if (payment.getPaymentStatus() == PaymentStatus.CONFIRMED) {
            throw new IllegalStateException("Payment already confirmed");
        }
        if (payment.getPaymentStatus() == PaymentStatus.CANCELLED) {
            throw new IllegalStateException("This payment has been cancelled");
        }
        if (requestValueTooHigh(payment, amount)) {
            throw new IllegalStateException("The amount missing for the order is: " + calculateMissingAmount(payment));
        }
    }

    private PaymentAttempt resolveAttempt(boolean retry, UUID attemptKey) {
        if (!retry) {
            return new PaymentAttempt();
        }
        if (attemptKey == null) {
            throw new IllegalStateException("To retry the attempt you must provide an attempt key");
        }
        PaymentAttempt attempt = findAttemptByIdempotenceKey(attemptKey);
        if (attempt.getPaymentAttemptStatus() == PaymentAttemptStatus.SUCCEEDED) {
            throw new IllegalStateException("This attempt has already succeeded");
        }
        return attempt;
    }

    private void applyAttemptResult(Payment payment, PaymentAttempt attempt, PaymentGatewayRequest request, PaymentGatewayResponse response, UUID idempotencyKey) {
        attempt.setPayment(payment);
        attempt.setPaymentAttemptStatus(response.paymentAttemptStatus());
        attempt.setGatewayTransactionId(response.transactionId());
        attempt.setFailureReason(response.failureReason());
        attempt.setIdempotencyKey(idempotencyKey);
        attempt.setPaymentMethod(request.paymentMethod());
        attempt.setAmountAttempted(request.amount());

        if (response.paymentAttemptStatus() == PaymentAttemptStatus.SUCCEEDED) {
            payment.setPaidAmount(payment.getPaidAmount().add(request.amount()));
            payment.setPaymentMethod(request.paymentMethod());
            boolean fullyPaid = payment.getPaidAmount().compareTo(payment.getOrderTotalAmount()) >= 0;
            payment.setPaymentStatus(fullyPaid ? PaymentStatus.CONFIRMED : PaymentStatus.PARTIALLY_PAID);
        } else if (response.paymentAttemptStatus() == PaymentAttemptStatus.FAILED) {
            if (payment.getPaymentStatus() != PaymentStatus.PARTIALLY_PAID) {
                payment.setPaymentStatus(PaymentStatus.PENDING);
            }
        } else {
            payment.setPaymentStatus(PaymentStatus.UNKNOW);
        }
    }

    @Transactional
    public PaymentGatewayResponse savePaymentAttempt(PaymentGatewayRequest request, boolean retry, UUID attemptKey) {
        Payment payment = findByOrderId(request.orderId());
        validatePayment(payment, request.amount());

        PaymentAttempt attempt = resolveAttempt(retry, attemptKey);
        PaymentGatewayResponse response = gateway.simulate(request);
        UUID idempotencyKey = retry ? attemptKey : response.paymentAttemptKey();

        applyAttemptResult(payment, attempt, request, response, idempotencyKey);

        attemptRepository.save(attempt);
        repository.save(payment);
        producer.publishPaymentOrder(new PaymentOrderResponse(payment.getOrderId(), request.amount(), payment.getPaymentStatus()));

        return new PaymentGatewayResponse(response.transactionId(), response.paymentAttemptStatus(),
                response.failureReason(), idempotencyKey);
    }

    private void validateRetryable(PaymentAttempt attempt) {
        if (attempt.getPaymentAttemptStatus() == PaymentAttemptStatus.SUCCEEDED) {
            throw new IllegalStateException("This attempt has already succeeded and cannot be retried");
        }
        if (attempt.getPaymentAttemptStatus() == PaymentAttemptStatus.FAILED) {
            throw new IllegalStateException("This attempt has failed, please try another one");
        }
        if (attempt.getAmountAttempted() == null || attempt.getAmountAttempted().signum() <= 0) {
            throw new IllegalStateException("This attempt has an invalid amount and cannot be retried");
        }
        if (attempt.getPaymentMethod() == null) {
            throw new IllegalStateException("This attempt has an invalid payment method and cannot be retried");
        }
    }

    @Transactional
    public PaymentGatewayResponse retryAttempt(UUID attemptKey) {
        PaymentAttempt attempt = findAttemptByIdempotenceKey(attemptKey);
        validateRetryable(attempt);

        PaymentGatewayRequest request = new PaymentGatewayRequest(
                attempt.getPayment().getOrderId(),
                attempt.getAmountAttempted(),
                attempt.getPaymentMethod());

        return savePaymentAttempt(request, true, attemptKey);
    }
}
