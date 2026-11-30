package com.nexus.commerce.payments.domain.entity;

import com.nexus.commerce.payments.domain.enums.PaymentMethod;
import com.nexus.commerce.payments.domain.enums.PaymentStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Entity
@Table(
        name = "payments",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uc_payment_order",
                        columnNames = "order_id"
                )
        }
)
@Getter
@Setter
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "order_id", nullable = false)
    private Long orderId; // TODO: ENTENDER COMO FAZER A RELAÇÃO ENTRE AS DUAS ENTIDADES DE PROJETOS DIFERENTES, SOMENTE VIVE O VALOR MESMO?

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method", nullable = false, length = 30)
    private PaymentMethod paymentMethod;

    @Column(name = "paid_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal paidAmount;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status", nullable = false, length = 30)
    private PaymentStatus paymentStatus;

    @Column(name = "expires_at")
    private Instant expiresAt;

    @PrePersist
    private void setPaymentStatusAndExpiration() {
        this.paymentStatus = PaymentStatus.PENDING;
        this.expiresAt = Instant.now().plus(2, ChronoUnit.DAYS);
    }

}