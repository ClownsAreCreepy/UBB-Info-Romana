<?php
require 'auth_check.php';

if ($_SESSION['role'] !== 'admin') {
    header("Location: main.php?error=unauthorized");
    exit();
}
// if we're here, then they be adminning
?>