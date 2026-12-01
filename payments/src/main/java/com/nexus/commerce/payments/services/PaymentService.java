package com.nexus.commerce.payments.services;

import com.nexus.commerce.payments.dto.OrderRequest;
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
    public void save(OrderRequest dto) {
        //Payment payment = mapper.toEntity(dto);
        producer.publishPayment(dto);
        //repository.save(payment);
        // TODO: FAZER UM RETORNO
        log.info("metodo não falhou");
    }

}
