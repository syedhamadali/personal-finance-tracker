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

$filters = [];
if (isset($_GET['type'])) $filters['type'] = $_GET['type'];
if (isset($_GET['start_date'])) $filters['start_date'] = $_GET['start_date'];
if (isset($_GET['end_date'])) $filters['end_date'] = $_GET['end_date'];

$stmt = $transaction->readAll($user_id, $filters);
$num = $stmt->rowCount();

if ($num > 0) {
    $transactions_arr = array();
    while ($row = $stmt->fetch(PDO::FETCH_ASSOC)) {
        extract($row);
        $transaction_item = array(
            "id" => $id,
            "amount" => $amount,
            "type" => $type,
            "note" => $note,
            "date" => $date,
            "category" => [
                "id" => $category_id,
                "name" => $category_name,
                "icon" => $category_icon,
                "color" => $category_color
            ]
        );
        array_push($transactions_arr, $transaction_item);
    }
    sendResponse("success", "Transactions found.", $transactions_arr);
} else {
    sendResponse("success", "No transactions found.", []);
}
?>
