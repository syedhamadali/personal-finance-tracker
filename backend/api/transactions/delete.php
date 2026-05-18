<?php
require_once __DIR__ . '/../../database/connection.php';
require_once __DIR__ . '/../../models/Transaction.php';
require_once __DIR__ . '/../../utils/response.php';

$database = new Database();
$db = $database->getConnection();

$token = getBearerToken();
$user_id = validateToken($db, $token);

if (!$user_id) {
    sendResponse("error", "Unauthorized access.", null, 401);
}

$transaction = new Transaction($db);
$data = json_decode(file_get_contents("php://input"));

if (!empty($data->id)) {
    $transaction->id = $data->id;
    $transaction->user_id = $user_id;

    if ($transaction->delete()) {
        sendResponse("success", "Transaction deleted successfully.");
    } else {
        sendResponse("error", "Unable to delete transaction.", null, 500);
    }
} else {
    sendResponse("error", "Incomplete data.", null, 400);
}
?>
