<?php
require 'auth_check.php';
require 'db_config.php';

if (isset($_POST['delete_btn'])) {
    $userId = $_SESSION['user_id'];

    // Find the current file path in the database
    $stmt = $mysqli_conn->prepare("SELECT profile_pic FROM users WHERE id = ?");
    $stmt->bind_param("i", $userId);
    $stmt->execute();
    $result = $stmt->get_result();
    $row = $result->fetch_assoc();
    
    $filePath = $row['profile_pic'];

    if ($filePath && $filePath !== '../uploads/profile_pics/default.png') {
        // file_exists checks if the file is actually there
        if (file_exists($filePath)) {
            unlink($filePath);
        }
    }

    // We reset the path to the default in the db
    try {
        $sql = "UPDATE users SET profile_pic = '../uploads/profile_pics/default.png' WHERE id = :id";
        $pdo_stmt = $pdo_conn->prepare($sql);
        $pdo_stmt->execute(['id' => $userId]);

        echo "Poza a fost ștearsă cu succes";
        header("Refresh: 2; URL=dashboard.php");
    } catch(PDOException $e) {
        die("Error: " . $e->getMessage());
    }
}
?>