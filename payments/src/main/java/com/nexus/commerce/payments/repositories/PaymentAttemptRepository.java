package com.nexus.commerce.payments.repositories;

import com.nexus.commerce.payments.domain.entity.PaymentAttempt;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentAttemptRepository extends JpaRepository<PaymentAttempt, Long> {
}