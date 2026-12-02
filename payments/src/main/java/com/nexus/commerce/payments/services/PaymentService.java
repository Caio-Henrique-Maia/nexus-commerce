package com.nexus.commerce.payments.services;

import com.nexus.commerce.payments.domain.entity.Payment;
import com.nexus.commerce.payments.domain.enums.PaymentStatus;
import com.nexus.commerce.payments.dto.PaymentRequest;
import com.nexus.commerce.payments.repositories.PaymentRepository;
import com.nexus.commerce.payments.producers.PaymentProducer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@RequiredArgsConstructor
@Service
public class PaymentService {

    private final PaymentRepository repository;
    private final PaymentProducer producer;

    @Transactional
    public void save(PaymentRequest dto) {
        Payment payment = new Payment();
        payment.setOrderId(dto.orderId());
        payment.setPaidAmount(dto.paidAmount());
        payment.setPaymentMethod(dto.paymentMethod());
        payment.setPaymentStatus(PaymentStatus.CONFIRMED);

        producer.publishPayment(dto);
        repository.save(payment);
        // TODO: SETAR TODOS OS CAMPOS
        log.info("Payment saved");
    }

}
