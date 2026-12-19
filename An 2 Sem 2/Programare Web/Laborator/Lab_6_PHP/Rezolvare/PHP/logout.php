<?php
session_start();
require 'db_config.php';

if (isset($_SESSION['user_id'])) {
    // clear token in db
    $user_id = $_SESSION['user_id'];
    $stmt = $mysqli_conn->prepare("UPDATE users SET remember_token = NULL WHERE id = ?");
    $stmt->bind_param("i", $user_id);
    $stmt->execute();
}

// clear cookie
setcookie('remember_me', '', time() - 3600, "/");

// destroy session
session_unset();
session_destroy();

header("Location: login.php");
exit();
?>