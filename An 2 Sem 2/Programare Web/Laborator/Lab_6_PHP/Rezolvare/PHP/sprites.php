<?php
require 'auth_check.php';
require 'db_config.php';

$userId = $_SESSION['user_id'];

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
  <link rel="icon" type="image/x-icon" href="../Images/favicon.ico">
  <link rel="stylesheet" href="../CSS/style-vertical.css">
</head>
<body>
  <nav class="main-menu">
    <ul>
      <li><a href="logout.php">Logout</a></li>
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
        <textarea id="contentPref" name="contentPref" rows="4" cols="30"><?php echo htmlspecialchars($content); ?></textarea><br><br>

        <input type="submit" value="Save Survey">
      </fieldset>
    </form>
  </main>
  <script src="https://code.jquery.com/jquery-3.7.1.min.js"></script>
  <script src="../JavaScript/sprites-logic.js"></script>
</body>
</html>