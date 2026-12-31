package com.smile.restaurant_support_ai.service;

import com.smile.restaurant_support_ai.entity.CustomerOrder;
import com.smile.restaurant_support_ai.repository.CustomerOrderRepository;
import org.springframework.stereotype.Service;

@Service
public class OrderService {

    private final CustomerOrderRepository repository;

    public OrderService(CustomerOrderRepository repository) {
        this.repository = repository;
    }

    public CustomerOrder getOrder(
            Long orderId,
            Long customerId
    ) {
        return repository.findByIdAndCustomerId(
                        orderId, customerId
                )
                .orElseThrow(() ->
                        new RuntimeException("Order not found")
                );
    }

    public CustomerOrder getOrder(
            Long orderId
    ) {
        return repository.findById(
                        orderId
                )
                .orElseThrow(() ->
                        new RuntimeException("Order not found")
                );
    }
}