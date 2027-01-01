package com.smile.restaurant_support_ai.tools;

import com.smile.restaurant_support_ai.entity.CustomerOrder;
import com.smile.restaurant_support_ai.service.OrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class OrderTools {

    private final OrderService orderService;

    public OrderTools(OrderService orderService) {
        this.orderService = orderService;
    }

    @Tool(description =
            "Get an existing customer's order information (includes customerId, Restaurant ). " +
                    "Never invent order status or refund eligibility.")
    public String getOrderStatus(Long orderId) {
        log.info("[TOOL] Getting customer order information: {}", orderId);

        CustomerOrder order =
                orderService.getOrder(orderId);

        return """
            Order ID: %s
            Customer ID: %s
            Restaurant: %s
            Status: %s
            Amount: %s
            Refund Eligible: %s
            """.formatted(
                order.getId(),
                order.getCustomerId(),
                order.getRestaurantName(),
                order.getStatus(),
                order.getTotalAmount(),
                order.isRefundEligible()
        );
    }
}