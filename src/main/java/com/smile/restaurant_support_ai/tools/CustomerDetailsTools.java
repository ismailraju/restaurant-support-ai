package com.smile.restaurant_support_ai.tools;

import com.smile.restaurant_support_ai.entity.CustomerDetails;
import com.smile.restaurant_support_ai.entity.CustomerOrder;
import com.smile.restaurant_support_ai.service.CustomerDetailsService;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

@Component
public class CustomerDetailsTools {

    private final CustomerDetailsService service;

    public CustomerDetailsTools(CustomerDetailsService service) {
        this.service = service;
    }

    @Tool(description =
            "Get an existing customer's details information.such as, age, status, name , customer ID. " +
                    "Never invent extra information.")
    public String getCustomerDetails() {


        Long customerId = 101L;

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