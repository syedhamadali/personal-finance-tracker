-- Personal Finance Tracker Database Schema
-- Created for XAMPP (MySQL/MariaDB)

CREATE DATABASE IF NOT EXISTS personal_finance_tracker;
USE personal_finance_tracker;

-- Users Table
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    token VARCHAR(255) DEFAULT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

-- Categories Table
CREATE TABLE IF NOT EXISTS categories (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    type ENUM('income', 'expense') NOT NULL,
    user_id INT NOT NULL, -- 0 for default/global categories
    icon VARCHAR(50) DEFAULT 'ic_category',
    color VARCHAR(20) DEFAULT '#000000',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

-- Transactions Table
CREATE TABLE IF NOT EXISTS transactions (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    category_id INT NOT NULL,
    amount DECIMAL(15, 2) NOT NULL,
    type ENUM('income', 'expense') NOT NULL,
    note TEXT,
    date DATE NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

-- Insert Default Categories
INSERT INTO categories (name, type, user_id, icon, color) VALUES 
('Salary', 'income', 1, 'ic_income', '#4CAF50'),
('Food', 'expense', 1, 'ic_food', '#F44336'),
('Rent', 'expense', 1, 'ic_home', '#2196F3'),
('Transport', 'expense', 1, 'ic_transport', '#FF9800'),
('Entertainment', 'expense', 1, 'ic_entertainment', '#9C27B0');
-- Note: User ID 1 is assumed for default categories or you can manually change it.
