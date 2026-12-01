package com.nexus.commerce.orders.repositories;

import com.nexus.commerce.orders.domain.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
}