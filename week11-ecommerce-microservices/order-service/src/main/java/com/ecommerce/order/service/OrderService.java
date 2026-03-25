package com.ecommerce.order.service;

import com.ecommerce.order.model.*;
import com.ecommerce.order.repository.OrderRepository;
import com.ecommerce.order.saga.OrderSagaManager;
import com.ecommerce.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;

@Slf4j @Service @RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderSagaManager sagaManager;

    @Transactional
    public Order createOrder(Order order) {
        order.setStatus(OrderStatus.PENDING);
        order.getItems().forEach(item -> {
            item.setOrder(order);
            item.setTotalPrice(item.getUnitPrice().multiply(
                java.math.BigDecimal.valueOf(item.getQuantity())));
        });
        Order saved = orderRepository.save(order);
        sagaManager.startOrderSaga(saved);
        return saved;
    }

    @Transactional(readOnly = true)
    public Order getById(UUID id) {
        return orderRepository.findById(id)
            .orElseThrow(() -> new BusinessException("ORDER_NOT_FOUND", "Order not found: " + id));
    }

    @Transactional(readOnly = true)
    public Page<Order> getByCustomer(UUID customerId, Pageable pageable) {
        return orderRepository.findByCustomerIdOrderByCreatedAtDesc(customerId, pageable);
    }

    @Transactional
    public void cancelOrder(UUID id, String reason) {
        Order order = getById(id);
        if (order.getStatus() == OrderStatus.CONFIRMED || order.getStatus() == OrderStatus.SHIPPED) {
            throw new BusinessException("ORDER_CANNOT_BE_CANCELLED",
                "Order in status " + order.getStatus() + " cannot be cancelled");
        }
        sagaManager.cancelOrder(id.toString(), reason);
    }
}
