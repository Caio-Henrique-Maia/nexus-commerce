package com.nexus.commerce.payments.repositories;

import com.nexus.commerce.payments.domain.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface PaymentRepository extends JpaRepository<Payment, UUID> {
}