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
$summary = $transaction->getSummary($user_id);

$income = $summary['total_income'] ?? 0;
$expense = $summary['total_expense'] ?? 0;
$balance = $income - $expense;

// Get monthly summary (last 6 months)
$monthly_query = "SELECT 
                    DATE_FORMAT(date, '%Y-%m') as month,
                    SUM(CASE WHEN type = 'income' THEN amount ELSE 0 END) as income,
                    SUM(CASE WHEN type = 'expense' THEN amount ELSE 0 END) as expense
                  FROM transactions 
                  WHERE user_id = :user_id 
                  GROUP BY month 
                  ORDER BY month DESC 
                  LIMIT 6";
$stmt = $db->prepare($monthly_query);
$stmt->bindParam(":user_id", $user_id);
$stmt->execute();
$monthly = $stmt->fetchAll(PDO::FETCH_ASSOC);

$data = [
    "total_income" => (float)$income,
    "total_expense" => (float)$expense,
    "balance" => (float)$balance,
    "monthly_summary" => $monthly
];

sendResponse("success", "Summary retrieved.", $data);
?>
