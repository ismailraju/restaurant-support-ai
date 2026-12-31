package com.smile.restaurant_support_ai.tools;

import com.smile.restaurant_support_ai.entity.CustomerOrder;
import com.smile.restaurant_support_ai.service.OrderService;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

@Component
public class OrderTools {

    private final OrderService orderService;

    public OrderTools(OrderService orderService) {
        this.orderService = orderService;
    }

    @Tool(description =
            "Get an existing customer's order information. " +
                    "Never invent order status or refund eligibility.")
    public String getOrderStatus(Long orderId) {

        // Learning-only customer identity.
        Long customerId = 101L;

        CustomerOrder order =
                orderService.getOrder(orderId, customerId);

        return """
            Order ID: %s
            Restaurant: %s
            Status: %s
            Amount: %s
            Refund Eligible: %s
            """.formatted(
                order.getId(),
                order.getRestaurantName(),
                order.getStatus(),
                order.getTotalAmount(),
                order.isRefundEligible()
        );
    }
}