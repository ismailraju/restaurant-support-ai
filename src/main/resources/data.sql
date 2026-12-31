INSERT INTO customer_order
(id, customer_id, restaurant_name, status,
 total_amount, refund_eligible)
VALUES
    (1001, 101, 'Kacchi Bhai', 'PREPARING',
     450.00, false);

INSERT INTO customer_order
(id, customer_id, restaurant_name, status,
 total_amount, refund_eligible)
VALUES
    (1002, 101, 'Sultan Dine', 'DELIVERED',
     650.00, true);