<?php
require 'auth_check.php';
require 'database/db_config.php';

header('Content-Type: application/json');

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    echo json_encode(['error' => 'Invalid request method. POST required.']);
    exit();
}

try {
    if (!isset($_POST['csrf_token']) || $_POST['csrf_token'] !== $_SESSION['csrf_token']) {
        echo json_encode(['error' => 'CSRF Token validation failed on saving user']);
        exit();
    }

    $id = isset($_POST['id']) ? (int)$_POST['id'] : 0;
    $username = isset($_POST['username']) ? trim($_POST['username']) : '';
    $role = isset($_POST['role']) ? trim($_POST['role']) : '';

    // Validation
    if ($id <= 0 || empty($username) || empty($role)) {
        echo json_encode(['error' => 'All fields (ID, Username, Role) are mandatory.']);
        exit();
    }

    $stmt = $pdo_conn->prepare("UPDATE users SET username = :user, role = :role WHERE id = :id");
    $stmt->execute([
        'user' => $username,
        'role' => $role,
        'id'   => $id
    ]);

    echo json_encode(['success' => true, 'message' => 'User modifications saved successfully!']);

} catch (PDOException $e) {
    echo json_encode(['error' => 'Database update failed: ' . $e->getMessage()]);
}
?>