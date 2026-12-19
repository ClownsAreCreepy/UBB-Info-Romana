<?php
require '../auth_check.php';
require '../database/db_config.php';

$userId = $_SESSION['user_id'];

// 1. LOGIC TO SAVE DATA (When user clicks Submit)
if ($_SERVER["REQUEST_METHOD"] == "POST") {
    // csrf token validation
    // Check if the token is missing, or if it doesn't match the session
    if (!isset($_POST['csrf_token']) || $_POST['csrf_token'] !== $_SESSION['csrf_token']) {
        die("CSRF Attack Detected! Token validation failed on survey save.");
    }
    
    $pForm = $_POST['favPlatform'];
    $pHours = $_POST['hoursSpent'];
    $pContent = $_POST['contentPref'];

    try {
        // SQLite syntax for "Insert or Update"
        $saveStmt = $pdo_conn->prepare("
            INSERT INTO autofill_data (user_id, fav_platform, hours_spent, content_pref) 
            VALUES (:uid, :plat, :hrs, :cont)
            ON CONFLICT(user_id) DO UPDATE SET 
                fav_platform = :plat, 
                hours_spent = :hrs, 
                content_pref = :cont
        ");
        
        $saveStmt->execute([
            'uid'   => $userId,
            'plat'  => $pForm,
            'hrs'   => $pHours,
            'cont'  => $pContent
        ]);
        
        // Refresh the page so the new data loads!
        header("Location: sprites.php");
        exit();
    } catch (PDOException $e) {
        die("Error saving: " . $e->getMessage());
    }
}

// 2. DATA FETCHING (To display on the page)
try {
    $stmt = $pdo_conn->prepare("SELECT * FROM autofill_data WHERE user_id = :uid");
    $stmt->execute(['uid' => $userId]);
    $data = $stmt->fetch(PDO::FETCH_ASSOC);

    // set default fill-in
    $favPlatform = $data['fav_platform'] ?? '';
    $hours = $data['hours_spent'] ?? 0;
    $content = $data['content_pref'] ?? '';
} catch (PDOException $e) {
    die("Error fetching data: " . $e->getMessage());
}
?>

<!DOCTYPE html>
<html lang="en-US">
<head>
  <title>IMDb 2 - Meniu Sprites</title>
  <meta charset="utf-8">
  <link rel="icon" type="image/x-icon" href="../../Images/favicon.ico">
  <link rel="stylesheet" href="../../CSS/style-vertical.css">
</head>
<body>
  <nav class="main-menu">
    <ul>
      <li><a href="../logout.php">Logout</a></li>
      <li><a href="main.php">Acasa</a></li>
      <li><a href="dashboard.php">Diverse</a></li>
      <?php if (isset($_SESSION['role']) && $_SESSION['role'] === 'admin'): ?>
        <li style="border: 1px solid #f5c518;">
            <a href="admin_panel.php" style="color: #f5c518;">admin panel</a>
        </li>
      <?php endif; ?>
    </ul>
  </nav>
  <main>
    <h1>Other platforms</h1>
    
    <h2>Social Media Survey</h2>
    <form id="socialForm" method="POST" action="sprites.php">
      <fieldset>
        <legend>Your Platform Habits:</legend>
        <!-- For CSRF 
        Put the token in a hidden input-->
        <input type="hidden" name="csrf_token" value="<?php echo $csrf_token; ?>">
        <label>Favorite Platform:</label>
        <select id="favPlatform" name="favPlatform">
          <option value="" <?php if($favPlatform == '') echo 'selected'; ?>>-- Select --</option>
          <option value="instagram" <?php if($favPlatform == 'instagram') echo 'selected'; ?>>Instagram</option>
          <option value="twitter" <?php if($favPlatform == 'twitter') echo 'selected'; ?>>Twitter</option>
          <option value="facebook" <?php if($favPlatform == 'facebook') echo 'selected'; ?>>Facebook</option>
        </select><br><br>

        <label>Hours spent per day (0-24):</label>
        <input type="number" id="hoursSpent" name="hoursSpent" value="<?php echo $hours; ?>"><br><br>

        <label>What type of movie content do you follow?</label><br>
        <!-- XSS: 
        remove htmlspecialschar() around $content to allow XSS 
        htmlspecialchars() turns < and > into text symbols like &lt and &gt which are inoffensive-->
        <textarea id="contentPref" name="contentPref" rows="4" cols="30"><?php echo htmlspecialchars($content); ?></textarea><br><br>

        <input type="submit" value="Save Survey">
      </fieldset>
    </form>
  </main>
  <script src="https://code.jquery.com/jquery-3.7.1.min.js"></script>
  <script src="../../JavaScript/sprites-logic.js"></script>
</body>
</html>