<?php
require_once __DIR__ . '/../../database/connection.php';
require_once __DIR__ . '/../../models/User.php';
require_once __DIR__ . '/../../utils/response.php';

$database = new Database();
$db = $database->getConnection();

if (!$db) {
    sendResponse("error", "Database connection failed.", null, 500);
}

$user = new User($db);

// Get posted data
$data = json_decode(file_get_contents("php://input"));

if (!empty($data->username) && !empty($data->email) && !empty($data->password)) {
    $user->username = $data->username;
    $user->email = $data->email;
    $user->password = $data->password;

    if (!filter_var($user->email, FILTER_VALIDATE_EMAIL)) {
        sendResponse("error", "Invalid email format.", null, 400);
    }

    if ($user->emailExists()) {
        sendResponse("error", "Email already exists.", null, 400);
    }

    if ($user->usernameExists()) {
        sendResponse("error", "Username already exists.", null, 400);
    }

    if ($user->register()) {
        // Generate a simple token
        $token = bin2hex(random_bytes(32));
        $user->updateToken($token);

        $user_data = [
            "id" => $db->lastInsertId(),
            "username" => $user->username,
            "email" => $user->email,
            "token" => $token
        ];

        sendResponse("success", "User registered successfully.", $user_data, 201);
    } else {
        sendResponse("error", "Unable to register user.", null, 500);
    }
} else {
    sendResponse("error", "Incomplete data.", null, 400);
}
?>
