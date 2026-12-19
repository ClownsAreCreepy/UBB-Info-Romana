<?php
require 'db_config.php';

$user = 'user';
$pass = password_hash('user', PASSWORD_BCRYPT);
$role = 'user';

$stmt = $mysqli_conn->prepare("INSERT INTO users (username, password, role) VALUES (?, ?, ?)");
$stmt->bind_param("sss", $user, $pass, $role);
$stmt->execute();

echo "Queen, your test admin is ready! 💅";
?>