package com.smile.restaurant_support_ai.service;

import com.smile.restaurant_support_ai.entity.CustomerDetails;
import com.smile.restaurant_support_ai.entity.CustomerOrder;
import com.smile.restaurant_support_ai.repository.CustomerDetailsRepository;
import com.smile.restaurant_support_ai.repository.CustomerOrderRepository;
import org.springframework.stereotype.Service;

@Service
public class CustomerDetailsService {

    private final CustomerDetailsRepository repository;

    public CustomerDetailsService(CustomerDetailsRepository repository) {
        this.repository = repository;
    }

    public CustomerDetails getCustomerDetails(
            Long customerId
    ) {
        return repository.findByCustomerId(
                        customerId
                )
                .orElseThrow(() ->
                        new RuntimeException("Customer not found")
                );
    }
}