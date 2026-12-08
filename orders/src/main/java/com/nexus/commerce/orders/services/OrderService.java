package com.nexus.commerce.orders.services;

import com.nexus.commerce.orders.domain.entity.Order;
import com.nexus.commerce.orders.domain.entity.OrderItem;
import com.nexus.commerce.orders.domain.entity.Product;
import com.nexus.commerce.orders.domain.enums.OrderStatus;
import com.nexus.commerce.orders.dto.OrderRequest;
import com.nexus.commerce.orders.dto.PaymentOrderRequest;
import com.nexus.commerce.orders.producers.OrderPaymentProducer;
import com.nexus.commerce.orders.repositories.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

@Slf4j
@RequiredArgsConstructor
@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductService productService;
    private final OrderPaymentProducer orderPaymentProducer;
    private final OrderEventService eventService;

    @Transactional
    public void saveOrder(List<OrderRequest> dtoList) {
        Order order = new Order();
        order.setStatus(OrderStatus.CREATED);

        // Agrupa as quantidades de produtos repetidos.
        Map<Long, Integer> productQuantities = new LinkedHashMap<>();

        for (OrderRequest dto : dtoList) {
            productQuantities.merge(
                    dto.productId(),
                    dto.quantity(),
                    Integer::sum
            );
        }

        BigDecimal totalAmount = BigDecimal.ZERO;

        List<OrderItem> items = new ArrayList<>();

        for (Map.Entry<Long, Integer> entry : productQuantities.entrySet()) {

            Long productId = entry.getKey();
            Integer quantity = entry.getValue();

            Product product = productService.findByIdOrThrow(productId);

            if (!productService.productAvailable(productId, quantity)) {
                throw new IllegalStateException("Product: " + productId + " unavailable");
            }

            // Atualiza o estoque.
            product.setStockQuantity(product.getStockQuantity() - quantity);

            OrderItem item = new OrderItem();
            item.setOrder(order);
            item.setProduct(product);
            item.setQuantity(quantity);
            item.setUnitPrice(product.getPrice());

            items.add(item);

            BigDecimal subtotal = product.getPrice()
                    .multiply(BigDecimal.valueOf(quantity));

            totalAmount = totalAmount.add(subtotal);
        }

        order.setItems(items);
        order.setTotalAmount(totalAmount);

        orderRepository.save(order);

        eventService.saveEventOrderCreated(new PaymentOrderRequest(UUID.randomUUID(), order.getId(), order.getTotalAmount()));

        //orderPaymentProducer.publishPaymentRequest(new PaymentOrderRequest(UUID.randomUUID(), order.getId(), order.getTotalAmount())); isso daqui sai para outro lugar
    }
}
