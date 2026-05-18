<?php
class Category {
    private $conn;
    private $table_name = "categories";

    public $id;
    public $name;
    public $type;
    public $user_id;
    public $icon;
    public $color;

    public function __construct($db) {
        $this->conn = $db;
    }

    public function create() {
        $query = "INSERT INTO " . $this->table_name . " (name, type, user_id, icon, color) VALUES (:name, :type, :user_id, :icon, :color)";
        $stmt = $this->conn->prepare($query);

        $this->name = htmlspecialchars(strip_tags($this->name));
        $this->type = htmlspecialchars(strip_tags($this->type));
        $this->icon = htmlspecialchars(strip_tags($this->icon));
        $this->color = htmlspecialchars(strip_tags($this->color));

        $stmt->bindParam(":name", $this->name);
        $stmt->bindParam(":type", $this->type);
        $stmt->bindParam(":user_id", $this->user_id);
        $stmt->bindParam(":icon", $this->icon);
        $stmt->bindParam(":color", $this->color);

        if ($stmt->execute()) {
            return true;
        }
        return false;
    }

    public function readAll($user_id) {
        $query = "SELECT * FROM " . $this->table_name . " WHERE user_id = :user_id OR user_id = 0 ORDER BY name ASC";
        $stmt = $this->conn->prepare($query);
        $stmt->bindParam(":user_id", $user_id);
        $stmt->execute();
        return $stmt;
    }

    public function delete() {
        $query = "DELETE FROM " . $this->table_name . " WHERE id = :id AND user_id = :user_id";
        $stmt = $this->conn->prepare($query);
        $stmt->bindParam(":id", $this->id);
        $stmt->bindParam(":user_id", $this->user_id);
        return $stmt->execute();
    }
}
?>
