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
$stmt = $category->readAll($user_id);
$num = $stmt->rowCount();

if ($num > 0) {
    $categories_arr = array();
    while ($row = $stmt->fetch(PDO::FETCH_ASSOC)) {
        extract($row);
        $category_item = array(
            "id" => $id,
            "name" => $name,
            "type" => $type,
            "icon" => $icon,
            "color" => $color
        );
        array_push($categories_arr, $category_item);
    }
    sendResponse("success", "Categories found.", $categories_arr);
} else {
    sendResponse("success", "No categories found.", []);
}
?>
