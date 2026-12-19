<?php
require 'auth_check.php'; 
require 'db_config.php';  

if (isset($_POST['submit_upload'])) {
    $file = $_FILES['profile_pic'];
    $userId = $_SESSION['user_id'];

    $fileTmpName = $file['tmp_name'];
    $fileExt = pathinfo($file['name'], PATHINFO_EXTENSION);
    $newFileName = "profile_" . $userId . "_" . time() . "." . $fileExt;
    
    // Relative path we will store in the db
    $dbPath = "../uploads/profile_pics/" . $newFileName; 
    
    // Physical path we put in the pics folder
    $physicalPath = "D:/xampp/htdocs/IMDb_Clone/uploads/profile_pics/" . $newFileName;

    if (move_uploaded_file($fileTmpName, $dbPath)) {
        
        try {
            $sql = "UPDATE users SET profile_pic = :pic WHERE id = :id";
            $stmt = $pdo_conn->prepare($sql);
            
            $stmt->execute([
                'pic' => $dbPath,
                'id'  => $userId
            ]);

            echo "File is moved succesfully";
            header("Refresh: 2; URL=dashboard.php"); // Send them back after 2 seconds
            
        } catch(PDOException $e) {
            unlink($dbPath); 
            die("Database error: " . $e->getMessage());
        }

    } else {
        echo "Error: Could not move the file to the permanent folder";
    }
}
?>