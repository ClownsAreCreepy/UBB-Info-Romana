<?php
require 'auth_check.php';

// Check if a file was requested in the URL
$requested_file = $_GET['file'] ?? '';

if (empty($requested_file)) {
    die("Please specify a file to view");
}

// PATH TRAVERSAL ATTACK
$base_dir = "../uploads/profile_pics/";
// basename() strips away any folder paths or ../ sequences leaving only the exact file name
$safe_file = basename($requested_file);

//$target_path = $base_dir . $requested_file;
$target_path = $base_dir . $safe_file;


if (file_exists($target_path)) {
    header('Content-Type: text/plain'); 
    readfile($target_path);
} else {
    echo "File not found at path: " . htmlspecialchars($target_path);
}

// ?file=ilies.png
?>