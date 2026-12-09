package com.nexus.commerce.orders.repositories;

import com.nexus.commerce.orders.domain.entity.OrderMessageEvent;
import com.nexus.commerce.orders.domain.enums.MessageStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface OrderMessageEventRepository extends JpaRepository<OrderMessageEvent, UUID> {

    List<OrderMessageEvent> findTop10ByStatusAndNextAttemptAtLessThanEqualOrderByCreatedAtAsc(MessageStatus status, Instant now);
}