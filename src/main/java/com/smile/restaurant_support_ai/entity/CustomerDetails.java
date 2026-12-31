package com.smile.restaurant_support_ai.entity;

import jakarta.persistence.*;
import lombok.Data;


@Entity
@Table(name = "customer_details")
@Data
public class CustomerDetails {

    @Id
    private Long id;

    private Long customerId;

    private String name;
    private Integer age;

    @Enumerated(EnumType.STRING)
    private EntityStatus status;


    // getters and setters

    enum EntityStatus {
        Enabled, Disabled
    }
}