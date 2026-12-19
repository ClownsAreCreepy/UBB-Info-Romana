<?php
session_start();
require 'db_config.php';

// If there is no session, check if there's a cookie
if (!isset($_SESSION['user_id']) && isset($_COOKIE['remember_me'])) {
    $token = $_COOKIE['remember_me'];

    // Look for this token in the database
    $stmt = $mysqli_conn->prepare("SELECT id, username, role FROM users WHERE remember_token = ?");
    $stmt->bind_param("s", $token);
    $stmt->execute();
    $result = $stmt->get_result();

    if ($row = $result->fetch_assoc()) {
        // Token matches, so we-create the session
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