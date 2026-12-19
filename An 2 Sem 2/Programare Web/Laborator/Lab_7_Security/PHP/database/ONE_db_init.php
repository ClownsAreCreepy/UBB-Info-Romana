<?php
// We define where our SQLite database file will live
$db_file = __DIR__ . "/imdb_live.db";

try {
    // Creating a new PDO connection to SQLite automatically creates the file if it doesn't exist!
    $db = new PDO("sqlite:" . $db_file);
    $db->setAttribute(PDO::ATTR_ERRMODE, PDO::ERRMODE_EXCEPTION);
    
    echo "<h2>SQLite Initialization Status:</h2>";
    echo "Database file created/connected successfully.<br>";

    // 1. CREATE USERS TABLE (SQLite syntax)
    // Note: AUTOINCREMENT is one word in SQLite and requires INTEGER PRIMARY KEY
    $db->exec("CREATE TABLE IF NOT EXISTS users (
        id INTEGER PRIMARY KEY AUTOINCREMENT,
        username TEXT NOT NULL UNIQUE,
        password TEXT NOT NULL,
        role TEXT DEFAULT 'student',
        remember_token TEXT DEFAULT NULL,
        profile_pic TEXT DEFAULT '../uploads/profile_pics/default.png'
    )");
    echo "Table 'users' is ready.<br>";

    // 2. CREATE AUTOFILL DATA TABLE
    $db->exec("CREATE TABLE IF NOT EXISTS autofill_data (
        id INTEGER PRIMARY KEY AUTOINCREMENT,
        user_id INTEGER NOT NULL UNIQUE,
        fav_platform TEXT DEFAULT '',
        hours_spent INTEGER DEFAULT 0,
        content_pref TEXT,
        FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
    )");
    echo "Table 'autofill_data' is ready.<br>";

    // 3. SEED THE ADMIN ACCOUNT
    $adminUser = 'admin';
    $adminPass = password_hash('admin', PASSWORD_DEFAULT);
    $adminRole = 'admin';

    $stmt = $db->prepare("INSERT OR IGNORE INTO users (id, username, password, role) VALUES (1, ?, ?, ?)");
    $stmt->execute([$adminUser, $adminPass, $adminRole]);
    echo "Admin account seeded (ID: 1, User: admin, Pass: admin).<br>";

    // 3.5 SEED THE NORMAL ACCOUNT
    $normalUser = 'user';
    $normalPass = password_hash('user', PASSWORD_DEFAULT);
    $normalRole = 'user';

    $stmt = $db->prepare("INSERT OR IGNORE INTO users (id, username, password, role) VALUES (2, ?, ?, ?)");
    $stmt->execute([$normalUser, $normalPass, $normalRole]);
    echo "User account seeded (ID: 1, User: user, Pass: user).<br>";
    
    // 4. SEED THE DEFAULT FORM VALUES FOR ADMIN
    $stmt2 = $db->prepare("INSERT OR IGNORE INTO autofill_data (user_id, fav_platform, hours_spent, content_pref) VALUES (1, 'twitter', 15, 'I love horror movies!')");
    $stmt2->execute();
    echo "Admin default form values seeded.<br>";
    
    echo "<br><b>Database fully migrated to SQLite, queen!</b>";

} catch (PDOException $e) {
    die("SQLite Initialization failed: " . $e->getMessage());
}
?>