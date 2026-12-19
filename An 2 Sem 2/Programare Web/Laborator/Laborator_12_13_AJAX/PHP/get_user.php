<?php
require 'auth_check.php';
require 'database/db_config.php';

// Tell the browser we are sending JSON data
header('Content-Type: application/json');

// Check if an ID was actually requested
$id = isset($_GET['id']) ? (int)$_GET['id'] : 0;

if ($id <= 0) {
    echo json_encode(['error' => 'Invalid or missing User ID.']);
    exit();
}

try {
    // Query the database for the specific user
    $stmt = $pdo_conn->prepare("SELECT id, username, role FROM users WHERE id = :id");
    $stmt->execute(['id' => $id]);
    $user = $stmt->fetch(PDO::FETCH_ASSOC);

    if ($user) {
        // Send the user data down the wire
        echo json_encode($user);
    } else {
        echo json_encode(['error' => 'User not found in database.']);
    }

} catch (PDOException $e) {
    echo json_encode(['error' => 'Database error: ' . $e->getMessage()]);
}
?>