package com.smile.restaurant_support_ai.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

import java.math.BigDecimal;

@Entity
@Table(name = "customer_order")
@Data
public class CustomerOrder {

    @Id
    private Long id;

    private Long customerId;

    private String restaurantName;

    private String status;

    private BigDecimal totalAmount;

    private boolean refundEligible;

    // getters and setters
}