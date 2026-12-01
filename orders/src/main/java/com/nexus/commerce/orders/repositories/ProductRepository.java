package com.nexus.commerce.orders.repositories;

import com.nexus.commerce.orders.domain.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {
}