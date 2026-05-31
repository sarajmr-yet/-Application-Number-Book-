<?php
require_once __DIR__ . '/../config/Database.php';

class ContactService {
    private $conn;
    private $table = "contact";

    public function __construct() {
        $db = new Database();
        $this->conn = $db->getConnection();
    }

    public function insert($name, $phone, $source = "mobile") {
        $sql  = "INSERT INTO {$this->table} (name, phone, source) VALUES (:name, :phone, :source)";
        $stmt = $this->conn->prepare($sql);
        return $stmt->execute([':name' => $name, ':phone' => $phone, ':source' => $source]);
    }

    public function getAll() {
        $sql  = "SELECT * FROM {$this->table} ORDER BY name ASC";
        $stmt = $this->conn->prepare($sql);
        $stmt->execute();
        return $stmt->fetchAll(PDO::FETCH_ASSOC);
    }

    public function search($keyword) {
        $sql  = "SELECT * FROM {$this->table} WHERE name LIKE :kw OR phone LIKE :kw ORDER BY name ASC";
        $stmt = $this->conn->prepare($sql);
        $stmt->execute([':kw' => '%' . $keyword . '%']);
        return $stmt->fetchAll(PDO::FETCH_ASSOC);
    }
}
