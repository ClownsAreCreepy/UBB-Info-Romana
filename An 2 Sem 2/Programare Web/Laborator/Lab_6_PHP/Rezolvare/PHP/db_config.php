<?php
$host = 'localhost';
$db_name = 'imdb';
$db_user = 'root';
$db_pass = '';

// MySQL
$mysqli_conn = mysqli_connect($host, $db_user, $db_pass, $db_name);

// Check if it failed
if (!$mysqli_conn) {
    die("MySQLi Connection failed: " . mysqli_connect_error());
}


// PDO
try {
    $pdo_conn = new PDO("mysql:host=$host;dbname=$db_name", $db_user, $db_pass);
    // This tells PDO to throw an error if it hits a problem
    $pdo_conn->setAttribute(PDO::ATTR_ERRMODE, PDO::ERRMODE_EXCEPTION);
} catch(PDOException $e) {
    die("PDO Connection failed: " . $e->getMessage());
}


// SQLite
try {
    $sqlite_conn = new PDO("sqlite:" . __DIR__ . "/extra_data.db");
} catch(PDOException $e) {
    die("SQLite Connection failed: " . $e->getMessage());
}
?>