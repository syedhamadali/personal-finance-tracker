<?php
class Transaction {
    private $conn;
    private $table_name = "transactions";

    public $id;
    public $user_id;
    public $category_id;
    public $amount;
    public $type;
    public $note;
    public $date;
    public $payment_method;

    public function __construct($db) {
        $this->conn = $db;
    }

    public function create() {
        $query = "INSERT INTO " . $this->table_name . " (user_id, category_id, amount, type, note, date, payment_method) 
                  VALUES (:user_id, :category_id, :amount, :type, :note, :date, :payment_method)";
        $stmt = $this->conn->prepare($query);

        $this->amount = htmlspecialchars(strip_tags($this->amount));
        $this->type = htmlspecialchars(strip_tags($this->type));
        $this->note = htmlspecialchars(strip_tags($this->note));
        $this->date = htmlspecialchars(strip_tags($this->date));
        $this->payment_method = htmlspecialchars(strip_tags($this->payment_method));

        $stmt->bindParam(":user_id", $this->user_id);
        $stmt->bindParam(":category_id", $this->category_id);
        $stmt->bindParam(":amount", $this->amount);
        $stmt->bindParam(":type", $this->type);
        $stmt->bindParam(":note", $this->note);
        $stmt->bindParam(":date", $this->date);
        $stmt->bindParam(":payment_method", $this->payment_method);

        if ($stmt->execute()) {
            return true;
        }
        return false;
    }

    public function readAll($user_id, $filters = []) {
        $query = "SELECT t.*, c.name as category_name, c.icon as category_icon, c.color as category_color 
                  FROM " . $this->table_name . " t
                  LEFT JOIN categories c ON t.category_id = c.id
                  WHERE t.user_id = :user_id";
        
        if (isset($filters['type'])) {
            $query .= " AND t.type = :type";
        }
        if (isset($filters['start_date']) && isset($filters['end_date'])) {
            $query .= " AND t.date BETWEEN :start_date AND :end_date";
        }

        $query .= " ORDER BY t.date DESC, t.created_at DESC";
        
        $stmt = $this->conn->prepare($query);
        $stmt->bindParam(":user_id", $user_id);
        
        if (isset($filters['type'])) {
            $stmt->bindParam(":type", $filters['type']);
        }
        if (isset($filters['start_date']) && isset($filters['end_date'])) {
            $stmt->bindParam(":start_date", $filters['start_date']);
            $stmt->bindParam(":end_date", $filters['end_date']);
        }

        $stmt->execute();
        return $stmt;
    }

    public function update() {
        $query = "UPDATE " . $this->table_name . " 
                  SET category_id = :category_id, amount = :amount, note = :note, date = :date, payment_method = :payment_method
                  WHERE id = :id AND user_id = :user_id";
        $stmt = $this->conn->prepare($query);

        $stmt->bindParam(":category_id", $this->category_id);
        $stmt->bindParam(":amount", $this->amount);
        $stmt->bindParam(":note", $this->note);
        $stmt->bindParam(":date", $this->date);
        $stmt->bindParam(":payment_method", $this->payment_method);
        $stmt->bindParam(":id", $this->id);
        $stmt->bindParam(":user_id", $this->user_id);

        return $stmt->execute();
    }

    public function delete() {
        $query = "DELETE FROM " . $this->table_name . " WHERE id = :id AND user_id = :user_id";
        $stmt = $this->conn->prepare($query);
        $stmt->bindParam(":id", $this->id);
        $stmt->bindParam(":user_id", $this->user_id);
        return $stmt->execute();
    }

    public function getSummary($user_id) {
        $query = "SELECT 
                    SUM(CASE WHEN type = 'income' THEN amount ELSE 0 END) as total_income,
                    SUM(CASE WHEN type = 'expense' THEN amount ELSE 0 END) as total_expense
                  FROM " . $this->table_name . " 
                  WHERE user_id = :user_id";
        $stmt = $this->conn->prepare($query);
        $stmt->bindParam(":user_id", $user_id);
        $stmt->execute();
        return $stmt->fetch(PDO::FETCH_ASSOC);
    }
}
?>
