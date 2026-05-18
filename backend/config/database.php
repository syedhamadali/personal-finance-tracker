<?php
/**
 * Database Configuration
 */
define('DB_HOST', 'localhost');
define('DB_USER', 'root');
define('DB_PASS', '');
define('DB_NAME', 'personal_finance_tracker');

// Set error reporting
error_reporting(E_ALL);
ini_set('display_errors', 0); // Hide errors in production

// Secret key for token generation (replace with a secure random string)
define('SECRET_KEY', 'your_super_secret_key_12345');
?>
