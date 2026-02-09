-- Insert sample users
INSERT INTO users (id, email, password, name, loyalty_points, created_at) VALUES
('a1b2c3d4-e5f6-7890-abcd-ef1234567890', 'john.doe@example.com', 'password123', 'John Doe', 2500, CURRENT_TIMESTAMP),
('b2c3d4e5-f6a7-8901-bcde-f12345678901', 'jane.smith@example.com', 'password123', 'Jane Smith', 1500, CURRENT_TIMESTAMP),
('c3d4e5f6-a7b8-9012-cdef-123456789012', 'bob.wilson@example.com', 'password123', 'Bob Wilson', 450, CURRENT_TIMESTAMP),
('d4e5f6a7-b8c9-0123-def1-234567890123', 'alice.brown@example.com', 'password123', 'Alice Brown', 8000, CURRENT_TIMESTAMP);

-- Insert sample carts
INSERT INTO carts (id, user_id, subtotal, updated_at) VALUES
('cart-001', 'a1b2c3d4-e5f6-7890-abcd-ef1234567890', 45.99, CURRENT_TIMESTAMP),
('cart-002', 'b2c3d4e5-f6a7-8901-bcde-f12345678901', 75.50, CURRENT_TIMESTAMP),
('cart-003', 'c3d4e5f6-a7b8-9012-cdef-123456789012', 15.99, CURRENT_TIMESTAMP),
('cart-004', 'd4e5f6a7-b8c9-0123-def1-234567890123', 120.00, CURRENT_TIMESTAMP);

-- Insert sample orders
INSERT INTO orders (id, user_id, subtotal, shipping_cost, tax, discount_applied, points_redeemed, total_amount, status, payment_method, created_at) VALUES
('order-001', 'a1b2c3d4-e5f6-7890-abcd-ef1234567890', 45.99, 5.00, 3.50, 0.00, 0, 54.49, 'PENDING', 'CREDIT_CARD', CURRENT_TIMESTAMP),
('order-002', 'b2c3d4e5-f6a7-8901-bcde-f12345678901', 75.50, 7.00, 6.00, 20.00, 2000, 68.50, 'CONFIRMED', 'PARTIAL', CURRENT_TIMESTAMP),
('order-003', 'd4e5f6a7-b8c9-0123-def1-234567890123', 120.00, 10.00, 9.50, 50.00, 5000, 89.50, 'CONFIRMED', 'PARTIAL', CURRENT_TIMESTAMP);

-- Insert sample point transactions
INSERT INTO point_transactions (id, user_id, type, points, description, order_id, timestamp, expiration_date) VALUES
('txn-001', 'a1b2c3d4-e5f6-7890-abcd-ef1234567890', 'EARNED', 2500, 'Points earned from purchase', NULL, CURRENT_TIMESTAMP, DATEADD('MONTH', 12, CURRENT_TIMESTAMP)),
('txn-002', 'b2c3d4e5-f6a7-8901-bcde-f12345678901', 'EARNED', 3500, 'Points earned from purchase', NULL, CURRENT_TIMESTAMP, DATEADD('MONTH', 12, CURRENT_TIMESTAMP)),
('txn-003', 'b2c3d4e5-f6a7-8901-bcde-f12345678901', 'REDEEMED', -2000, 'Points redeemed for order order-002', 'order-002', CURRENT_TIMESTAMP, NULL),
('txn-004', 'd4e5f6a7-b8c9-0123-def1-234567890123', 'EARNED', 13000, 'Points earned from purchase', NULL, CURRENT_TIMESTAMP, DATEADD('MONTH', 12, CURRENT_TIMESTAMP)),
('txn-005', 'd4e5f6a7-b8c9-0123-def1-234567890123', 'REDEEMED', -5000, 'Points redeemed for order order-003', 'order-003', CURRENT_TIMESTAMP, NULL);