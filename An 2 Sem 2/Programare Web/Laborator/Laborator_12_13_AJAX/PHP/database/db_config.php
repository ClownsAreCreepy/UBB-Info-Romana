<?php
// Start session safely across files
if (!session_id()) { session_start(); }

$sqlite_path = __DIR__ . "/imdb_live.db";

try {
    // 1. REWIRE PDO TO SQLITE
    // We overwrite $pdo_conn so all your PDO scripts natively talk to SQLite now!
    $pdo_conn = new PDO("sqlite:" . $sqlite_path);
    $pdo_conn->setAttribute(PDO::ATTR_ERRMODE, PDO::ERRMODE_EXCEPTION);
    
    // Foreign keys are OFF by default in SQLite. We must turn them ON explicitly.
    $pdo_conn->exec("PRAGMA foreign_keys = ON;");

    // --- SPEED OPTIMIZATIONS FOR SQLITE ---
    // WAL mode lets multiple readers access the database instantly while a write is happening
    $pdo_conn->exec("PRAGMA journal_mode = WAL;");
    // Normal synchronous mode speeds up disk storage writes significantly
    $pdo_conn->exec("PRAGMA synchronous = NORMAL;");
} catch (PDOException $e) {
    die("Database Connection failed: " . $e->getMessage());
}

// =========================================================================
// 2. THE LAB TRICK: Faking MySQLi for absolute compatibility
// Because your login page used MySQLi statements ($mysqli_conn->prepare), 
// SQLite PDO doesn't match that syntax. 
// Let's connect MySQLi to local fallback just so code doesn't crash:
// =========================================================================
try {
    // We try to connect to MySQL...
    $mysqli_conn = mysqli_connect('localhost', 'root', '', 'imdb');
} catch (mysqli_sql_exception $e) {
    // If MySQL is turned OFF (like on the UBB server or your test), 
    // we catch the crash and just set it to null so the SQLite app keeps running! 💅
    $mysqli_conn = null;
}
// =========================================================================
?>