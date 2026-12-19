<?php
require 'auth_check.php'; 
require 'database/db_config.php';  

if (isset($_POST['submit_upload'])) {
    // csrf token validation
    // Check if the token is missing, or if it doesn't match the session
    if (!isset($_POST['csrf_token']) || $_POST['csrf_token'] !== $_SESSION['csrf_token']) {
        die("CSRF Attack Detected! Token validation failed on pfp upload.");
    }
    
    $file = $_FILES['profile_pic'];
    $userId = $_SESSION['user_id'];

    $fileTmpName = $file['tmp_name'];
    $fileExt = pathinfo($file['name'], PATHINFO_EXTENSION);
    
    // UFU
    $isSafeToUpload = true;
    
    // Checking the file
    $isSafeToUpload = false;
    // Check for basic upload errors
    if ($file['error'] === UPLOAD_ERR_OK) {
        // Check File Size (Max 2MB)
        if ($file['size'] <= 2097152) {  
            // Check Extension Whitelist
            $allowedExts = ['jpg', 'jpeg', 'png', 'gif'];
            if (in_array($fileExt, $allowedExts)) {
                // Check actual file DNA (MIME Type)
                $fileMimeType = mime_content_type($fileTmpName);
                $allowedMimes = ['image/jpeg', 'image/png', 'image/gif'];
                if (in_array($fileMimeType, $allowedMimes)) {
                    
                    // Mathematically verify it's an image
                    if (getimagesize($fileTmpName) !== false) {
                        $isSafeToUpload = true;
                    } else { $errorMsg = "File is not a valid image structure."; }
                } else { $errorMsg = "Invalid MIME type."; }
            } else { $errorMsg = "Invalid file extension."; }
        } else { $errorMsg = "File is too large (Max 2MB)."; }
    } else { $errorMsg = "System upload error."; }

    if ($isSafeToUpload) {
        $newFileName = "profile_" . $userId . "_" . time() . "." . $fileExt;
        $dbPath = "../uploads/profile_pics/" . $newFileName; 
        if (move_uploaded_file($fileTmpName, $dbPath)) {
            
            try {
                $sql = "UPDATE users SET profile_pic = :pic WHERE id = :id";
                $stmt = $pdo_conn->prepare($sql);
                
                $stmt->execute([
                    'pic' => $dbPath,
                    'id'  => $userId
                ]);

                header("Location: site_pages/dashboard.php");
                exit();
            } catch(PDOException $e) {
                unlink($dbPath); 
                die("Database error: " . $e->getMessage());
            }

        } else {
            echo "Error: Could not move the file to the permanent folder";
        }
    } else {
        die("Upload Blocked: " . $errorMsg);
    }
}
?>