package com.nexus.commerce.orders.repositories;

import com.nexus.commerce.orders.domain.entity.OrderEvents;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface OrderEventsRepository extends JpaRepository<OrderEvents, UUID> {
}