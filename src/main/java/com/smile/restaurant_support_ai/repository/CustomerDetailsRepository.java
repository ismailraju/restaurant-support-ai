package com.smile.restaurant_support_ai.repository;

import com.smile.restaurant_support_ai.entity.CustomerDetails;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CustomerDetailsRepository extends JpaRepository<CustomerDetails, Long> {

    Optional<CustomerDetails> findByCustomerId(Long customerId);
}