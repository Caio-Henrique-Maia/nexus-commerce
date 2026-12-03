package com.nexus.commerce.payments.repositories;

import com.nexus.commerce.payments.domain.entity.Payment;
import com.nexus.commerce.payments.domain.enums.PaymentMethod;
import org.springframework.data.jpa.repository.JpaRepository;

import javax.swing.text.html.Option;
import java.util.Optional;
import java.util.UUID;

public interface PaymentRepository extends JpaRepository<Payment, UUID> {
    Optional<Payment> findByOrderId(Long orderId);
}