<?php
require_once __DIR__ . '/../config/database.php';

class Database {
    private $host = DB_HOST;
    private $db_name = DB_NAME;
    private $username = DB_USER;
    private $password = DB_PASS;
    public $conn;

    public function getConnection() {
        $this->conn = null;

        try {
            $this->conn = new PDO("mysql:host=" . $this->host . ";dbname=" . $this->db_name, $this->username, $this->password);
            $this->conn->setAttribute(PDO::ATTR_ERRMODE, PDO::ERRMODE_EXCEPTION);
            $this->conn->exec("set names utf8");
        } catch(PDOException $exception) {
            // If database doesn't exist, we might want to handle it or create it
            // For now, just echo the error
            error_log("Connection error: " . $exception->getMessage());
        }

        return $this->conn;
    }

    /**
     * Helper to get connection without specifying DB name initially (for setup)
     */
    public function getRawConnection() {
        try {
            $conn = new PDO("mysql:host=" . $this->host, $this->username, $this->password);
            $conn->setAttribute(PDO::ATTR_ERRMODE, PDO::ERRMODE_EXCEPTION);
            return $conn;
        } catch(PDOException $exception) {
            error_log("Raw connection error: " . $exception->getMessage());
            return null;
        }
    }
}
?>
