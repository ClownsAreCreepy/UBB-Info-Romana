<?php
require 'auth_check.php';
require 'database/db_config.php';

if (isset($_POST['delete_btn'])) {
    // csrf token validation
    // Check if the token is missing, or if it doesn't match the session
    if (!isset($_POST['csrf_token']) || $_POST['csrf_token'] !== $_SESSION['csrf_token']) {
        die("CSRF Attack Detected! Token validation failed on pfp deletion.");
    }
    $userId = $_SESSION['user_id'];

    $stmt = $pdo_conn->prepare("SELECT profile_pic FROM users WHERE id = :id");
    $stmt->execute(['id' => $userId]);
    $row = $stmt->fetch(PDO::FETCH_ASSOC);
    
    $filePath = $row['profile_pic'] ?? null;

    if ($filePath && $filePath !== '../uploads/profile_pics/default.png') {
        if (file_exists($filePath)) {
            unlink($filePath); 
        }
    }

    try {
        $sql = "UPDATE users SET profile_pic = '../uploads/profile_pics/default.png' WHERE id = :id";
        $pdo_stmt = $pdo_conn->prepare($sql);
        $pdo_stmt->execute(['id' => $userId]);

        header("Location: site_pages/dashboard.php");
        exit();
    } catch(PDOException $e) {
        die("Error: " . $e->getMessage());
    }
}
?>