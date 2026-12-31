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

INSERT INTO customer_order
(id, customer_id, restaurant_name, status,
 total_amount, refund_eligible)
VALUES
    (1003, 102, 'Tasty Treat', 'DELIVERED',
     600.00, true);


INSERT INTO  customer_details
    ("AGE","STATUS","CUSTOMER_ID","NAME")
VALUES
    (32,'Enabled',101,'Raju');


INSERT INTO  customer_details
("AGE","STATUS","CUSTOMER_ID","NAME")
VALUES
    (2,'Enabled',102,'Lyana');