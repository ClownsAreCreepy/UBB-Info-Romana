<?php
session_start();
require 'database/db_config.php';

// Global csf token generator
// If the user logs in and doesn't have a token, we create one master token for their whole session
if (empty($_SESSION['csrf_token'])) {
    $_SESSION['csrf_token'] = bin2hex(random_bytes(32));
}
// -----------------------------------

// If there is no session, check if there's a cookie
if (!isset($_SESSION['user_id']) && isset($_COOKIE['remember_me'])) {
    $token = $_COOKIE['remember_me'];

    $stmt = $pdo_conn->prepare("SELECT id, username, role FROM users WHERE remember_token = :token");
    $stmt->execute(['token' => $token]);
    if ($row = $stmt->fetch(PDO::FETCH_ASSOC)) {
        $_SESSION['user_id'] = $row['id'];
        $_SESSION['username'] = $row['username'];
        $_SESSION['role'] = $row['role'];
    }
}

// If no session, kick to login
if (!isset($_SESSION['user_id'])) {
    header("Location: login.php");
    exit();
}
?>