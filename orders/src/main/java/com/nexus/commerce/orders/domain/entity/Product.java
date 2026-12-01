
package com.nexus.commerce.orders.domain.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "products")
@Getter
@Setter
@NoArgsConstructor
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, length = 150)
    private String name;

    // NUMERIC(12,2): até 12 dígitos no total, com 2 casas decimais.
    @Column(name = "price", nullable = false, precision = 12, scale = 2)
    private BigDecimal price;

    // Estoque inicializado em zero para novas instâncias Java.
    @Column(name = "stock_quantity", nullable = false)
    private Integer stockQuantity = 0;
}
