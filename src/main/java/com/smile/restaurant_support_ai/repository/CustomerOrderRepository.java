package com.smile.restaurant_support_ai.repository;

import com.smile.restaurant_support_ai.entity.CustomerOrder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CustomerOrderRepository
        extends JpaRepository<CustomerOrder, Long> {

    Optional<CustomerOrder> findByIdAndCustomerId(
            Long id,
            Long customerId
    );
    Optional<CustomerOrder> findById(
            Long id
    );
}