package com.smile.restaurant_support_ai.tools;

import com.smile.restaurant_support_ai.entity.CustomerDetails;
import com.smile.restaurant_support_ai.service.CustomerDetailsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class CustomerDetailsTools {

    private final CustomerDetailsService service;

    public CustomerDetailsTools(CustomerDetailsService service) {
        this.service = service;
    }

    @Tool(description =
            "Get a customer's details (name, age, status) by customerId. " +
            "Use this after getting order information when you need the customer's name/details. " +
            "Never invent extra information.")
    public String getCustomerDetails(Long customerId) {
        log.info("[TOOL] Getting customer details for customerId: {}", customerId);

        CustomerDetails customerDetails =
                service.getCustomerDetails(customerId);

        return """
            Customer ID: %s
            Name: %s
            Age: %s
            Status: %s
            """.formatted(
                customerDetails.getCustomerId(),
                customerDetails.getName(),
                customerDetails.getAge(),
                customerDetails.getStatus()
        );
    }
}
