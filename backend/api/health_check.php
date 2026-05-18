<?php
require_once __DIR__ . '/../database/connection.php';
require_once __DIR__ . '/../utils/response.php';

$database = new Database();
$db = $database->getConnection();

if ($db) {
    sendResponse("success", "Backend and Database are connected correctly!");
} else {
    sendResponse("error", "Backend is running, but Database connection failed.", null, 500);
}
?>
