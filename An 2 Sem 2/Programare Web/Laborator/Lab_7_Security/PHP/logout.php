<?php
session_start();
require 'database/db_config.php';

if (isset($_SESSION['user_id'])) {
    $user_id = $_SESSION['user_id'];
    $stmt = $pdo_conn->prepare("UPDATE users SET remember_token = NULL WHERE id = :id");
    $stmt->execute(['id' => $user_id]);
}

// clear cookie
setcookie('remember_me', '', time() - 3600, "/");

// destroy session
session_unset();
session_destroy();

header("Location: site_pages/login.php");
exit();
?>