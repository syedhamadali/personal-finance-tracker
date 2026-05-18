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

if (!empty($data->category_id) && !empty($data->amount) && !empty($data->type) && !empty($data->date)) {
    $transaction->user_id = $user_id;
    $transaction->category_id = $data->category_id;
    $transaction->amount = $data->amount;
    $transaction->type = $data->type;
    $transaction->note = isset($data->note) ? $data->note : "";
    $transaction->date = $data->date;
    $transaction->payment_method = isset($data->payment_method) ? $data->payment_method : "Cash";

    if ($transaction->create()) {
        sendResponse("success", "Transaction added successfully.", null, 201);
    } else {
        sendResponse("error", "Unable to add transaction.", null, 500);
    }
} else {
    sendResponse("error", "Incomplete data.", null, 400);
}
?>
