package com.nexus.commerce.orders.repositories;

import com.nexus.commerce.orders.domain.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {
}