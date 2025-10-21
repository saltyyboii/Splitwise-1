-- ============================================
-- Splitwise App - Comprehensive Sample Data
-- ============================================
-- This file populates the database with realistic test data

USE splitwise_app;

-- ============================================
-- 1. Insert Currencies
-- ============================================
INSERT INTO currencies (code, name, symbol, exchange_rate_to_inr) VALUES
('INR', 'Indian Rupee', '₹', 1.0000),
('USD', 'US Dollar', '$', 83.2500),
('EUR', 'Euro', '€', 90.1500),
('GBP', 'British Pound', '£', 105.7500),
('JPY', 'Japanese Yen', '¥', 0.5600),
('AUD', 'Australian Dollar', 'A$', 54.2000),
('CAD', 'Canadian Dollar', 'C$', 61.3000);

-- ============================================
-- 2. Insert Users (with hashed passwords)
-- ============================================
-- Password for all users: "password123"
-- Hashed using SHA-256: 8c6976e5b5410415bde908bd4dee15dfb167a9c873fc4bb8a81f6f2ab448a918

INSERT INTO users (name, email, password, currency_preference, phone, is_active) VALUES
('Hitesh Kumar', 'hitesh@email.com', '8c6976e5b5410415bde908bd4dee15dfb167a9c873fc4bb8a81f6f2ab448a918', 'INR', '+91-9876543210', TRUE),
('Priya Sharma', 'priya@email.com', '8c6976e5b5410415bde908bd4dee15dfb167a9c873fc4bb8a81f6f2ab448a918', 'INR', '+91-9876543211', TRUE),
('Rahul Verma', 'rahul@email.com', '8c6976e5b5410415bde908bd4dee15dfb167a9c873fc4bb8a81f6f2ab448a918', 'INR', '+91-9876543212', TRUE),
('Anjali Patel', 'anjali@email.com', '8c6976e5b5410415bde908bd4dee15dfb167a9c873fc4bb8a81f6f2ab448a918', 'INR', '+91-9876543213', TRUE),
('Vikram Singh', 'vikram@email.com', '8c6976e5b5410415bde908bd4dee15dfb167a9c873fc4bb8a81f6f2ab448a918', 'USD', '+1-555-0123', TRUE),
('Neha Gupta', 'neha@email.com', '8c6976e5b5410415bde908bd4dee15dfb167a9c873fc4bb8a81f6f2ab448a918', 'INR', '+91-9876543214', TRUE),
('Arjun Reddy', 'arjun@email.com', '8c6976e5b5410415bde908bd4dee15dfb167a9c873fc4bb8a81f6f2ab448a918', 'EUR', '+44-20-1234-5678', TRUE);

-- ============================================
-- 3. Insert Groups
-- ============================================
INSERT INTO `groups` (name, description, created_by, is_active) VALUES
('Weekend Trip - Goa', 'Beach vacation expenses for the gang', 1, TRUE),
('Office Lunch Gang', 'Daily lunch expenses with colleagues', 1, TRUE),
('Apartment Rent & Bills', 'Monthly apartment expenses', 2, TRUE),
('College Friends Reunion', 'Reunion dinner and activities', 3, TRUE),
('Movie Night Squad', 'Weekend movie and snacks', 1, TRUE);

-- ============================================
-- 4. Insert User-Group Relationships
-- ============================================
-- Group 1: Weekend Trip - Goa (Hitesh, Priya, Rahul, Anjali)
INSERT INTO user_groups (user_id, group_id, is_admin) VALUES
(1, 1, TRUE),   -- Hitesh (admin)
(2, 1, FALSE),  -- Priya
(3, 1, FALSE),  -- Rahul
(4, 1, FALSE);  -- Anjali

-- Group 2: Office Lunch Gang (Hitesh, Vikram, Neha)
INSERT INTO user_groups (user_id, group_id, is_admin) VALUES
(1, 2, TRUE),   -- Hitesh (admin)
(5, 2, FALSE),  -- Vikram
(6, 2, FALSE);  -- Neha

-- Group 3: Apartment Rent & Bills (Priya, Anjali, Neha)
INSERT INTO user_groups (user_id, group_id, is_admin) VALUES
(2, 3, TRUE),   -- Priya (admin)
(4, 3, FALSE),  -- Anjali
(6, 3, FALSE);  -- Neha

-- Group 4: College Friends Reunion (Rahul, Arjun, Hitesh)
INSERT INTO user_groups (user_id, group_id, is_admin) VALUES
(3, 4, TRUE),   -- Rahul (admin)
(7, 4, FALSE),  -- Arjun
(1, 4, FALSE);  -- Hitesh

-- Group 5: Movie Night Squad (Hitesh, Priya, Rahul)
INSERT INTO user_groups (user_id, group_id, is_admin) VALUES
(1, 5, TRUE),   -- Hitesh (admin)
(2, 5, FALSE),  -- Priya
(3, 5, FALSE);  -- Rahul

-- ============================================
-- 5. Insert Expenses with Different Split Types
-- ============================================

-- Expense 1: Hotel Booking (Group 1 - Goa Trip)
INSERT INTO expenses (group_id, payer_id, amount, category, description, date, currency, split_type, is_settled) VALUES
(1, 1, 8000.00, '✈️ Travel', 'Beach Resort Booking - 2 Nights', '2024-10-10 14:30:00', 'INR', 'EQUAL', FALSE);
SET @expense1_id = LAST_INSERT_ID();

-- Expense 2: Dinner at Restaurant (Group 1 - Goa Trip)
INSERT INTO expenses (group_id, payer_id, amount, category, description, date, currency, split_type, is_settled) VALUES
(1, 2, 2400.00, '🍔 Food & Dining', 'Seafood Dinner at Beach Shack', '2024-10-11 20:15:00', 'INR', 'EQUAL', FALSE);
SET @expense2_id = LAST_INSERT_ID();

-- Expense 3: Scooter Rental (Group 1 - Goa Trip)
INSERT INTO expenses (group_id, payer_id, amount, category, description, date, currency, split_type, is_settled) VALUES
(1, 3, 1600.00, '🚗 Transportation', 'Scooter Rental for 2 Days', '2024-10-10 10:00:00', 'INR', 'EQUAL', FALSE);
SET @expense3_id = LAST_INSERT_ID();

-- Expense 4: Office Lunch (Group 2)
INSERT INTO expenses (group_id, payer_id, amount, category, description, date, currency, split_type, is_settled) VALUES
(2, 1, 750.00, '🍔 Food & Dining', 'Team Lunch at Italian Restaurant', '2024-10-15 13:00:00', 'INR', 'EQUAL', FALSE);
SET @expense4_id = LAST_INSERT_ID();

-- Expense 5: Monthly Rent (Group 3 - Apartment)
INSERT INTO expenses (group_id, payer_id, amount, category, description, date, currency, split_type, is_settled) VALUES
(3, 2, 30000.00, '🏠 Utilities', 'October Apartment Rent', '2024-10-01 09:00:00', 'INR', 'EQUAL', FALSE);
SET @expense5_id = LAST_INSERT_ID();

-- Expense 6: Electricity Bill (Group 3 - Apartment)
INSERT INTO expenses (group_id, payer_id, amount, category, description, date, currency, split_type, is_settled) VALUES
(3, 4, 1500.00, '💡 Utilities', 'October Electricity Bill', '2024-10-05 11:00:00', 'INR', 'EQUAL', FALSE);
SET @expense6_id = LAST_INSERT_ID();

-- Expense 7: Reunion Dinner (Group 4)
INSERT INTO expenses (group_id, payer_id, amount, category, description, date, currency, split_type, is_settled) VALUES
(4, 3, 3600.00, '🍔 Food & Dining', 'College Reunion Dinner at Hotel', '2024-10-08 19:30:00', 'INR', 'EQUAL', FALSE);
SET @expense7_id = LAST_INSERT_ID();

-- Expense 8: Movie Tickets (Group 5)
INSERT INTO expenses (group_id, payer_id, amount, category, description, date, currency, split_type, is_settled) VALUES
(5, 1, 900.00, '🎬 Entertainment', 'Movie Tickets for Latest Blockbuster', '2024-10-14 18:00:00', 'INR', 'EQUAL', FALSE);
SET @expense8_id = LAST_INSERT_ID();

-- Expense 9: Snacks & Drinks (Group 5)
INSERT INTO expenses (group_id, payer_id, amount, category, description, date, currency, split_type, is_settled) VALUES
(5, 2, 450.00, '🍔 Food & Dining', 'Popcorn and Soft Drinks', '2024-10-14 18:15:00', 'INR', 'EQUAL', FALSE);
SET @expense9_id = LAST_INSERT_ID();

-- Expense 10: Grocery Shopping (Group 3)
INSERT INTO expenses (group_id, payer_id, amount, category, description, date, currency, split_type, is_settled) VALUES
(3, 6, 2500.00, '🛍️ Shopping', 'Monthly Grocery Run at Supermarket', '2024-10-12 16:00:00', 'INR', 'EQUAL', FALSE);
SET @expense10_id = LAST_INSERT_ID();

-- Expense 11: Gas Refill (Group 3)
INSERT INTO expenses (group_id, payer_id, amount, category, description, date, currency, split_type, is_settled) VALUES
(3, 2, 900.00, '💡 Utilities', 'LPG Gas Cylinder Refill', '2024-10-07 10:30:00', 'INR', 'EQUAL', FALSE);
SET @expense11_id = LAST_INSERT_ID();

-- Expense 12: Water Sports (Group 1 - Goa Trip)
INSERT INTO expenses (group_id, payer_id, amount, category, description, date, currency, split_type, is_settled) VALUES
(1, 4, 3200.00, '🎬 Entertainment', 'Parasailing and Jet Ski', '2024-10-11 11:00:00', 'INR', 'EQUAL', FALSE);
SET @expense12_id = LAST_INSERT_ID();

-- Expense 13: Coffee Break (Group 2)
INSERT INTO expenses (group_id, payer_id, amount, category, description, date, currency, split_type, is_settled) VALUES
(2, 5, 300.00, '🍔 Food & Dining', 'Afternoon Coffee at Cafe', '2024-10-16 15:30:00', 'INR', 'EQUAL', FALSE);
SET @expense13_id = LAST_INSERT_ID();

-- Expense 14: Internet Bill (Group 3)
INSERT INTO expenses (group_id, payer_id, amount, category, description, date, currency, split_type, is_settled) VALUES
(3, 4, 1200.00, '💡 Utilities', 'Monthly Internet Broadband', '2024-10-03 12:00:00', 'INR', 'EQUAL', FALSE);
SET @expense14_id = LAST_INSERT_ID();

-- Expense 15: Cab to Airport (Group 1 - Settled)
INSERT INTO expenses (group_id, payer_id, amount, category, description, date, currency, split_type, is_settled) VALUES
(1, 1, 1200.00, '🚗 Transportation', 'Uber to Airport', '2024-10-09 06:00:00', 'INR', 'EQUAL', TRUE);
SET @expense15_id = LAST_INSERT_ID();

-- ============================================
-- 6. Insert Expense Participants (Who Owes What)
-- ============================================

-- Expense 1: Hotel (8000 / 4 = 2000 each)
INSERT INTO expense_participants (expense_id, user_id, amount_owed) VALUES
(@expense1_id, 2, 2000.00),  -- Priya owes Hitesh
(@expense1_id, 3, 2000.00),  -- Rahul owes Hitesh
(@expense1_id, 4, 2000.00);  -- Anjali owes Hitesh

-- Expense 2: Dinner (2400 / 4 = 600 each)
INSERT INTO expense_participants (expense_id, user_id, amount_owed) VALUES
(@expense2_id, 1, 600.00),   -- Hitesh owes Priya
(@expense2_id, 3, 600.00),   -- Rahul owes Priya
(@expense2_id, 4, 600.00);   -- Anjali owes Priya

-- Expense 3: Scooter (1600 / 4 = 400 each)
INSERT INTO expense_participants (expense_id, user_id, amount_owed) VALUES
(@expense3_id, 1, 400.00),   -- Hitesh owes Rahul
(@expense3_id, 2, 400.00),   -- Priya owes Rahul
(@expense3_id, 4, 400.00);   -- Anjali owes Rahul

-- Expense 4: Office Lunch (750 / 3 = 250 each)
INSERT INTO expense_participants (expense_id, user_id, amount_owed) VALUES
(@expense4_id, 5, 250.00),   -- Vikram owes Hitesh
(@expense4_id, 6, 250.00);   -- Neha owes Hitesh

-- Expense 5: Rent (30000 / 3 = 10000 each)
INSERT INTO expense_participants (expense_id, user_id, amount_owed) VALUES
(@expense5_id, 4, 10000.00), -- Anjali owes Priya
(@expense5_id, 6, 10000.00); -- Neha owes Priya

-- Expense 6: Electricity (1500 / 3 = 500 each)
INSERT INTO expense_participants (expense_id, user_id, amount_owed) VALUES
(@expense6_id, 2, 500.00),   -- Priya owes Anjali
(@expense6_id, 6, 500.00);   -- Neha owes Anjali

-- Expense 7: Reunion Dinner (3600 / 3 = 1200 each)
INSERT INTO expense_participants (expense_id, user_id, amount_owed) VALUES
(@expense7_id, 7, 1200.00),  -- Arjun owes Rahul
(@expense7_id, 1, 1200.00);  -- Hitesh owes Rahul

-- Expense 8: Movie Tickets (900 / 3 = 300 each)
INSERT INTO expense_participants (expense_id, user_id, amount_owed) VALUES
(@expense8_id, 2, 300.00),   -- Priya owes Hitesh
(@expense8_id, 3, 300.00);   -- Rahul owes Hitesh

-- Expense 9: Snacks (450 / 3 = 150 each)
INSERT INTO expense_participants (expense_id, user_id, amount_owed) VALUES
(@expense9_id, 1, 150.00),   -- Hitesh owes Priya
(@expense9_id, 3, 150.00);   -- Rahul owes Priya

-- Expense 10: Grocery (2500 / 3 = 833.33 each)
INSERT INTO expense_participants (expense_id, user_id, amount_owed) VALUES
(@expense10_id, 2, 833.33),  -- Priya owes Neha
(@expense10_id, 4, 833.33);  -- Anjali owes Neha

-- Expense 11: Gas (900 / 3 = 300 each)
INSERT INTO expense_participants (expense_id, user_id, amount_owed) VALUES
(@expense11_id, 4, 300.00),  -- Anjali owes Priya
(@expense11_id, 6, 300.00);  -- Neha owes Priya

-- Expense 12: Water Sports (3200 / 4 = 800 each)
INSERT INTO expense_participants (expense_id, user_id, amount_owed) VALUES
(@expense12_id, 1, 800.00),  -- Hitesh owes Anjali
(@expense12_id, 2, 800.00),  -- Priya owes Anjali
(@expense12_id, 3, 800.00);  -- Rahul owes Anjali

-- Expense 13: Coffee (300 / 3 = 100 each)
INSERT INTO expense_participants (expense_id, user_id, amount_owed) VALUES
(@expense13_id, 1, 100.00),  -- Hitesh owes Vikram
(@expense13_id, 6, 100.00);  -- Neha owes Vikram

-- Expense 14: Internet (1200 / 3 = 400 each)
INSERT INTO expense_participants (expense_id, user_id, amount_owed) VALUES
(@expense14_id, 2, 400.00),  -- Priya owes Anjali
(@expense14_id, 6, 400.00);  -- Neha owes Anjali

-- Expense 15: Cab (SETTLED - 1200 / 4 = 300 each)
INSERT INTO expense_participants (expense_id, user_id, amount_owed) VALUES
(@expense15_id, 2, 300.00),  -- Priya owes Hitesh
(@expense15_id, 3, 300.00),  -- Rahul owes Hitesh
(@expense15_id, 4, 300.00);  -- Anjali owes Hitesh

-- ============================================
-- 7. Insert Some Settlements (Paid Back)
-- ============================================
INSERT INTO settlements (payer_id, receiver_id, amount, currency, expense_id, settlement_date, notes) VALUES
(2, 1, 300.00, 'INR', @expense15_id, '2024-10-12 10:00:00', 'Paid back cab fare via UPI'),
(3, 1, 300.00, 'INR', @expense15_id, '2024-10-12 10:30:00', 'Settled cab expense'),
(4, 1, 300.00, 'INR', @expense15_id, '2024-10-13 09:00:00', 'Cab payment cleared');

-- Partial settlement for Office Lunch
INSERT INTO settlements (payer_id, receiver_id, amount, currency, expense_id, settlement_date, notes) VALUES
(5, 1, 250.00, 'INR', @expense4_id, '2024-10-16 14:00:00', 'Lunch payment - Vikram');

-- ============================================
-- 8. Insert Transactions (Payment History)
-- ============================================
INSERT INTO transactions (from_user_id, to_user_id, amount, currency, transaction_date, payment_method, notes, status) VALUES
-- Settlements related to expenses
(2, 1, 300.00, 'INR', '2024-10-12 10:00:00', 'UPI', 'Cab fare - Goa Trip', 'COMPLETED'),
(3, 1, 300.00, 'INR', '2024-10-12 10:30:00', 'CASH', 'Cab settlement', 'COMPLETED'),
(4, 1, 300.00, 'INR', '2024-10-13 09:00:00', 'BANK_TRANSFER', 'Airport cab payment', 'COMPLETED'),
(5, 1, 250.00, 'INR', '2024-10-16 14:00:00', 'UPI', 'Office lunch payment', 'COMPLETED'),

-- Direct payments between friends
(6, 2, 1000.00, 'INR', '2024-10-05 16:00:00', 'UPI', 'Grocery shopping advance', 'COMPLETED'),
(4, 2, 500.00, 'INR', '2024-10-08 12:00:00', 'CASH', 'Electricity bill share', 'COMPLETED'),
(1, 3, 400.00, 'INR', '2024-10-14 09:00:00', 'UPI', 'Scooter rental payment', 'PENDING');

-- ============================================
-- 9. Insert Notifications
-- ============================================
INSERT INTO notifications (user_id, title, message, type, is_read, created_at) VALUES
(1, 'Payment Received', 'Priya paid you ₹300 for Cab to Airport', 'PAYMENT_RECEIVED', FALSE, '2024-10-12 10:01:00'),
(1, 'Payment Received', 'Rahul paid you ₹300 for Cab to Airport', 'PAYMENT_RECEIVED', FALSE, '2024-10-12 10:31:00'),
(1, 'New Expense Added', 'Anjali added ₹3200 for Water Sports in Weekend Trip - Goa', 'EXPENSE_ADDED', FALSE, '2024-10-11 11:05:00'),
(2, 'Expense Reminder', 'You owe Hitesh ₹2000 for Hotel Booking', 'REMINDER', FALSE, '2024-10-16 09:00:00'),
(3, 'Payment Reminder', 'Your payment of ₹600 to Priya is pending', 'REMINDER', FALSE, '2024-10-16 09:00:00'),
(1, 'Group Invitation', 'Rahul added you to College Friends Reunion', 'GROUP_INVITE', TRUE, '2024-10-01 10:00:00'),
(5, 'Payment Received', 'Thanks for settling ₹250 for Office Lunch!', 'PAYMENT_RECEIVED', FALSE, '2024-10-16 14:01:00');

-- ============================================
-- 10. Insert Friends/Connections
-- ============================================
INSERT INTO friends (user_id, friend_id, status, created_at) VALUES
-- Hitesh's friends
(1, 2, 'ACCEPTED', '2024-09-01 10:00:00'),
(1, 3, 'ACCEPTED', '2024-09-01 11:00:00'),
(1, 4, 'ACCEPTED', '2024-09-01 12:00:00'),
(1, 5, 'ACCEPTED', '2024-09-05 14:00:00'),
(1, 6, 'ACCEPTED', '2024-09-10 15:00:00'),
(1, 7, 'ACCEPTED', '2024-09-15 16:00:00'),

-- Other friendships
(2, 3, 'ACCEPTED', '2024-09-02 10:00:00'),
(2, 4, 'ACCEPTED', '2024-09-02 11:00:00'),
(2, 6, 'ACCEPTED', '2024-09-03 12:00:00'),
(3, 4, 'ACCEPTED', '2024-09-02 13:00:00'),
(3, 7, 'ACCEPTED', '2024-09-05 14:00:00'),
(4, 6, 'ACCEPTED', '2024-09-03 15:00:00'),
(5, 6, 'ACCEPTED', '2024-09-08 16:00:00');

-- ============================================
-- Summary of Sample Data
-- ============================================
-- Users: 7 (Hitesh, Priya, Rahul, Anjali, Vikram, Neha, Arjun)
-- Groups: 5 (Goa Trip, Office Lunch, Apartment, Reunion, Movie Night)
-- Expenses: 15 (1 settled, 14 pending)
-- Settlements: 4 records
-- Transactions: 7 records
-- Notifications: 7 records
-- Friends: 13 connections

-- To view current balances for Hitesh (user_id = 1), you can run:
-- SELECT * FROM expense_participants ep
-- JOIN expenses e ON ep.expense_id = e.id
-- WHERE (ep.user_id = 1 OR e.payer_id = 1) AND e.is_settled = FALSE;

SELECT '✓ Sample data loaded successfully!' AS Status;
SELECT 'Total Users: 7, Total Groups: 5, Total Expenses: 15' AS Summary;
