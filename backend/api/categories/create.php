<?php
require_once __DIR__ . '/../../database/connection.php';
require_once __DIR__ . '/../../models/Category.php';
require_once __DIR__ . '/../../utils/response.php';

$database = new Database();
$db = $database->getConnection();

$token = getBearerToken();
$user_id = validateToken($db, $token);

if (!$user_id) {
    sendResponse("error", "Unauthorized access.", null, 401);
}

$category = new Category($db);
$data = json_decode(file_get_contents("php://input"));

if (!empty($data->name) && !empty($data->type)) {
    $category->name = $data->name;
    $category->type = $data->type;
    $category->user_id = $user_id;
    $category->icon = isset($data->icon) ? $data->icon : 'ic_category';
    $category->color = isset($data->color) ? $data->color : '#000000';

    if ($category->create()) {
        sendResponse("success", "Category created successfully.", null, 201);
    } else {
        sendResponse("error", "Unable to create category.", null, 500);
    }
} else {
    sendResponse("error", "Incomplete data.", null, 400);
}
?>
