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

$data = json_decode(file_get_contents("php://input"));

if (!empty($data->email) && !empty($data->password)) {
    $user->email = $data->email;
    
    if ($user->login($data->password)) {
        // Generate a simple token (in production use JWT)
        $token = bin2hex(random_bytes(32));
        $user->updateToken($token);

        $user_data = [
            "id" => $user->id,
            "username" => $user->username,
            "email" => $user->email,
            "token" => $token
        ];

        sendResponse("success", "Login successful.", $user_data);
    } else {
        sendResponse("error", "Invalid email or password.", null, 401);
    }
} else {
    sendResponse("error", "Incomplete data.", null, 400);
}
?>
