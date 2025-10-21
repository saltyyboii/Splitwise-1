-- Splitwise App Database Schema (Enhanced)
-- Drop database if exists and create fresh
DROP DATABASE IF EXISTS splitwise_app;
CREATE DATABASE splitwise_app;
USE splitwise_app;

-- Create currencies table first (no dependencies)
CREATE TABLE currencies (
    id INT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(10) NOT NULL UNIQUE,
    name VARCHAR(50) NOT NULL,
    symbol VARCHAR(5) NOT NULL,
    exchange_rate_to_inr DECIMAL(10,4) NOT NULL DEFAULT 1.0000,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Create users table
CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    currency_preference VARCHAR(10) DEFAULT 'INR',
    phone VARCHAR(20),
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (currency_preference) REFERENCES currencies(code) ON UPDATE CASCADE,
    INDEX idx_email (email)
);

-- Create groups table
CREATE TABLE `groups` (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    created_by INT NOT NULL,
    created_on DATETIME DEFAULT CURRENT_TIMESTAMP,
    is_active BOOLEAN DEFAULT TRUE,
    FOREIGN KEY (created_by) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_created_by (created_by)
);

-- Create user_groups junction table (many-to-many relationship)
CREATE TABLE user_groups (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    group_id INT NOT NULL,
    joined_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    is_admin BOOLEAN DEFAULT FALSE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (group_id) REFERENCES `groups`(id) ON DELETE CASCADE,
    UNIQUE KEY unique_user_group (user_id, group_id),
    INDEX idx_user_id (user_id),
    INDEX idx_group_id (group_id)
);

-- Create expenses table
CREATE TABLE expenses (
    id INT AUTO_INCREMENT PRIMARY KEY,
    group_id INT,
    payer_id INT NOT NULL,
    amount DECIMAL(10,2) NOT NULL CHECK (amount > 0),
    category VARCHAR(50) DEFAULT 'General',
    description TEXT,
    date DATETIME DEFAULT CURRENT_TIMESTAMP,
    currency VARCHAR(10) DEFAULT 'INR',
    split_type ENUM('EQUAL', 'EXACT', 'PERCENTAGE', 'ITEMIZED') DEFAULT 'EQUAL',
    is_settled BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (group_id) REFERENCES `groups`(id) ON DELETE SET NULL,
    FOREIGN KEY (payer_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (currency) REFERENCES currencies(code) ON UPDATE CASCADE,
    INDEX idx_group_id (group_id),
    INDEX idx_payer_id (payer_id),
    INDEX idx_date (date),
    INDEX idx_category (category)
);

-- Create expense_items table (for itemized expenses)
CREATE TABLE expense_items (
    id INT AUTO_INCREMENT PRIMARY KEY,
    expense_id INT NOT NULL,
    item_name VARCHAR(100) NOT NULL,
    item_price DECIMAL(10,2) NOT NULL CHECK (item_price > 0),
    assigned_to_user_id INT NOT NULL,
    quantity INT DEFAULT 1,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (expense_id) REFERENCES expenses(id) ON DELETE CASCADE,
    FOREIGN KEY (assigned_to_user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_expense_id (expense_id),
    INDEX idx_assigned_to (assigned_to_user_id)
);

-- Create expense_participants table (who owes what)
CREATE TABLE expense_participants (
    id INT AUTO_INCREMENT PRIMARY KEY,
    expense_id INT NOT NULL,
    user_id INT NOT NULL,
    amount_owed DECIMAL(10,2) NOT NULL,
    is_paid BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (expense_id) REFERENCES expenses(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_expense_id (expense_id),
    INDEX idx_user_id (user_id)
);

-- Create settlements table
CREATE TABLE settlements (
    id INT AUTO_INCREMENT PRIMARY KEY,
    from_user_id INT NOT NULL,
    to_user_id INT NOT NULL,
    amount DECIMAL(10,2) NOT NULL CHECK (amount > 0),
    date DATETIME DEFAULT CURRENT_TIMESTAMP,
    status VARCHAR(20) DEFAULT 'COMPLETED',
    group_id INT,
    currency VARCHAR(10) DEFAULT 'INR',
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (from_user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (to_user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (group_id) REFERENCES `groups`(id) ON DELETE SET NULL,
    FOREIGN KEY (currency) REFERENCES currencies(code) ON UPDATE CASCADE,
    CHECK (from_user_id != to_user_id),
    INDEX idx_from_user (from_user_id),
    INDEX idx_to_user (to_user_id),
    INDEX idx_status (status),
    INDEX idx_date (date)
);

-- Create transactions table (all money movements)
CREATE TABLE transactions (
    id INT AUTO_INCREMENT PRIMARY KEY,
    payer_id INT NOT NULL,
    receiver_id INT NOT NULL,
    amount DECIMAL(10,2) NOT NULL CHECK (amount > 0),
    transaction_type ENUM('EXPENSE', 'SETTLEMENT', 'REFUND') DEFAULT 'EXPENSE',
    reference_id INT,
    transaction_date DATETIME DEFAULT CURRENT_TIMESTAMP,
    currency VARCHAR(10) DEFAULT 'INR',
    description TEXT,
    FOREIGN KEY (payer_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (receiver_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (currency) REFERENCES currencies(code) ON UPDATE CASCADE,
    INDEX idx_payer (payer_id),
    INDEX idx_receiver (receiver_id),
    INDEX idx_date (transaction_date),
    INDEX idx_type (transaction_type)
);

-- Insert default currencies with symbols
INSERT INTO currencies (code, name, symbol, exchange_rate_to_inr) VALUES
('INR', 'Indian Rupee', '₹', 1.0000),
('USD', 'US Dollar', '$', 83.0000),
('EUR', 'Euro', '€', 90.0000),
('GBP', 'British Pound', '£', 102.0000),
('JPY', 'Japanese Yen', '¥', 0.5500),
('CAD', 'Canadian Dollar', 'C$', 61.0000),
('AUD', 'Australian Dollar', 'A$', 53.0000),
('SGD', 'Singapore Dollar', 'S$', 61.0000),
('AED', 'UAE Dirham', 'د.إ', 22.5000),
('CNY', 'Chinese Yuan', '¥', 11.5000);

-- Insert sample users (password: "password123" - will be hashed in application)
INSERT INTO users (name, email, password, currency_preference, phone) VALUES
('John Doe', 'john.doe@email.com', '482c811da5d5b4bc6d497ffa98491e38', 'USD', '+1-555-0101'),
('Jane Smith', 'jane.smith@email.com', '482c811da5d5b4bc6d497ffa98491e38', 'INR', '+91-98765-43210'),
('Mike Johnson', 'mike.johnson@email.com', '482c811da5d5b4bc6d497ffa98491e38', 'EUR', '+44-7700-900123'),
('Sarah Wilson', 'sarah.wilson@email.com', '482c811da5d5b4bc6d497ffa98491e38', 'INR', '+91-98765-43211'),
('David Brown', 'david.brown@email.com', '482c811da5d5b4bc6d497ffa98491e38', 'GBP', '+44-7700-900124');

-- Insert sample groups
INSERT INTO `groups` (name, description, created_by) VALUES
('Trip to Goa', 'Weekend trip expenses', 1),
('Office Lunch', 'Daily office lunch expenses', 2),
('Apartment Expenses', 'Monthly apartment bills', 3),
('Movie Night', 'Friday movie and dinner', 1);

-- Insert user-group memberships
INSERT INTO user_groups (user_id, group_id, is_admin) VALUES
(1, 1, TRUE), (2, 1, FALSE), (3, 1, FALSE), (4, 1, FALSE),
(2, 2, TRUE), (1, 2, FALSE), (4, 2, FALSE), (5, 2, FALSE),
(3, 3, TRUE), (4, 3, FALSE), (5, 3, FALSE),
(1, 4, TRUE), (2, 4, FALSE), (3, 4, FALSE);

-- Insert sample expenses
INSERT INTO expenses (group_id, payer_id, amount, category, description, date, currency, split_type) VALUES
(1, 1, 5000.00, 'Accommodation', 'Hotel booking for 2 nights', '2025-10-15 14:30:00', 'INR', 'EQUAL'),
(1, 2, 1500.00, 'Food', 'Breakfast at beach cafe', '2025-10-15 09:00:00', 'INR', 'EQUAL'),
(2, 2, 800.00, 'Food', 'Office lunch - Pizza', '2025-10-16 13:00:00', 'INR', 'EQUAL'),
(3, 3, 15000.00, 'Utilities', 'Monthly electricity bill', '2025-10-10 10:00:00', 'INR', 'EQUAL'),
(4, 1, 1200.00, 'Entertainment', 'Movie tickets', '2025-10-16 18:00:00', 'INR', 'EQUAL');

-- Insert expense participants (who owes what)
INSERT INTO expense_participants (expense_id, user_id, amount_owed) VALUES
(1, 2, 1250.00), (1, 3, 1250.00), (1, 4, 1250.00),
(2, 1, 375.00), (2, 3, 375.00), (2, 4, 375.00),
(3, 1, 200.00), (3, 4, 200.00), (3, 5, 200.00),
(4, 4, 5000.00), (4, 5, 5000.00),
(5, 2, 300.00), (5, 3, 300.00);

-- Insert sample settlements
INSERT INTO settlements (from_user_id, to_user_id, amount, group_id, currency, description) VALUES
(2, 1, 1250.00, 1, 'INR', 'Settlement for Goa hotel'),
(3, 2, 375.00, 2, 'INR', 'Lunch payment'),
(4, 3, 5000.00, 3, 'INR', 'Electricity bill share');

-- Insert sample transactions
INSERT INTO transactions (payer_id, receiver_id, amount, transaction_type, reference_id, currency, description) VALUES
(1, 2, 1250.00, 'EXPENSE', 1, 'INR', 'Payment for hotel booking'),
(2, 1, 375.00, 'EXPENSE', 2, 'INR', 'Payment for breakfast'),
(2, 1, 1250.00, 'SETTLEMENT', 1, 'INR', 'Settlement for Goa trip');

COMMIT;
