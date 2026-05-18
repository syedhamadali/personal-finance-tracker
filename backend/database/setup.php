<?php
error_reporting(E_ALL);
ini_set('display_errors', 1);
require_once __DIR__ . '/connection.php';

$database = new Database();
$db = $database->getRawConnection();

if (!$db) {
    die(json_encode(["status" => "error", "message" => "Could not connect to MySQL server."]));
}

try {
    // Create Database
    $db->exec("CREATE DATABASE IF NOT EXISTS " . DB_NAME);
    $db->exec("USE " . DB_NAME);

    // Create Users Table
    $query = "CREATE TABLE IF NOT EXISTS users (
        id INT AUTO_INCREMENT PRIMARY KEY,
        username VARCHAR(50) NOT NULL UNIQUE,
        email VARCHAR(100) NOT NULL UNIQUE,
        password VARCHAR(255) NOT NULL,
        token VARCHAR(255) DEFAULT NULL,
        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8;";
    $db->exec($query);

    // Create Categories Table
    $query = "CREATE TABLE IF NOT EXISTS categories (
        id INT AUTO_INCREMENT PRIMARY KEY,
        name VARCHAR(50) NOT NULL,
        type ENUM('income', 'expense') NOT NULL,
        user_id INT NOT NULL,
        icon VARCHAR(50) DEFAULT 'ic_category',
        color VARCHAR(20) DEFAULT '#000000',
        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
        FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8;";
    $db->exec($query);

    // Create Transactions Table
    $query = "CREATE TABLE IF NOT EXISTS transactions (
        id INT AUTO_INCREMENT PRIMARY KEY,
        user_id INT NOT NULL,
        category_id INT NOT NULL,
        amount DECIMAL(15, 2) NOT NULL,
        type ENUM('income', 'expense') NOT NULL,
        note TEXT,
        date DATE NOT NULL,
        payment_method VARCHAR(50) DEFAULT 'Cash',
        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
        FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
        FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE CASCADE
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8;";
    $db->exec($query);

    // Insert Default Categories for common use cases
    // We'll do this in a separate function or if needed

    echo json_encode(["status" => "success", "message" => "Database and tables created successfully."]);

} catch (PDOException $e) {
    echo json_encode(["status" => "error", "message" => "Setup failed: " . $e->getMessage()]);
}
?>
