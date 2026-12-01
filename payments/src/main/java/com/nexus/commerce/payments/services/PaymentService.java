package com.nexus.commerce.payments.services;

import com.nexus.commerce.payments.dto.PaymentRequest;
import com.nexus.commerce.payments.domain.entity.Payment;
import com.nexus.commerce.payments.mappers.PaymentMapper;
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
    private final PaymentMapper mapper;

    @Transactional
    public void save(PaymentRequest dto) {
        Payment payment = mapper.toEntity(dto);
        producer.publishPayment(dto);
        repository.save(payment);
        // TODO: FAZER UM RETORNO
    }

}
