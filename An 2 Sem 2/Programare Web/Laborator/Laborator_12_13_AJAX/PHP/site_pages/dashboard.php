<?php
require '../auth_check.php';
require '../database/db_config.php';

$userId = $_SESSION['user_id'];
$csrf_token = $_SESSION['csrf_token'];
try {
    $stmt = $pdo_conn->prepare("SELECT profile_pic FROM users WHERE id = :id");
    $stmt->execute(['id' => $userId]);
    $user = $stmt->fetch(PDO::FETCH_ASSOC);
} catch (PDOException $e) {
    die("Database error: " . $e->getMessage());
}

$dbPic = $user['profile_pic'] ?? '../uploads/profile_pics/default.png';
$currentPic = "../" . $dbPic;
?>

<!DOCTYPE html>
<html lang="en-US">
<head>
  <title>IMDb 2 - Dashboard</title>
  <meta charset="utf-8">
  <link rel="icon" type="image/x-icon" href="../../Images/favicon.ico">
  <link rel="stylesheet" href="../../CSS/style-responsive.css">
</head>
<body>

  <nav class="main-menu">
    <ul>
      <li><a href="../logout.php">Logout</a></li>
      <li><a href="main.php">Acasa</a></li>
      <li><a href="sprites.php">Alte Platforme</a></li>
      <?php if (isset($_SESSION['role']) && $_SESSION['role'] === 'admin'): ?>
        <li style="border: 1px solid #f5c518;">
            <a href="admin_panel.php" style="color: #f5c518;">admin panel</a>
        </li>
      <?php endif; ?>
    </ul>
  </nav>

  <main>
    <section class="widget-card">
    <h3>Poza ta actuală</h3>
     <div id="profile-display">
        <img src="<?php echo $currentPic; ?>" alt="Profile" width="150" style="border-radius: 50%; border: 3px solid #f5c518;">
        <br><br>
        <form action="../delete_pic.php" method="POST">
            <!-- For CSRF 
            Put the token in a hidden input-->
            <input type="hidden" name="csrf_token" value="<?php echo $csrf_token; ?>">
            <input type="submit" name="delete_btn" value="Sterge Poza" 
                   style="background-color: #dc3545; color: white;" 
                   onclick="return confirm('Sigur vrei să stergi poza?');">
        </form>
     </div>
    </section>

    <section class="widget-card">
        <h3>Poza ta actuală</h3>
        <form action="../upload_logic.php" method="POST" enctype="multipart/form-data">
            <!-- For CSRF 
            Put the token in a hidden input-->
            <input type="hidden" name="csrf_token" value="<?php echo $csrf_token; ?>">
            <input type="file" name="profile_pic" accept="image/*" required>
            <br><br>
            <input type="submit" name="submit_upload" value="Încarcă Poza" 
                   style="background-color: #f5c518; color: #121212; font-weight: bold; cursor: pointer;">
        </form>
    </section>
    <h1>Statistici</h1>
    
    <section class="widget-container">
      <div class="widget-card">
        <h3>Utilizatori Activi</h3>
        <p class="widget-number">1,204</p>
      </div>
      <div class="widget-card">
        <h3>Filme Adăugate</h3>
        <p class="widget-number">342</p>
      </div>
      <div class="widget-card">
        <h3>Recenzii Noi</h3>
        <p class="widget-number">89</p>
      </div>
    </section>

    <br><br>
    
    <h2>Alte filme faine</h2>
    
    <div class="carousel-container">
      <div id="carouselSlide" class="carousel-slide">
        <a id="carouselLink" href="#" target="_blank" class="carousel-content">
          <h3 id="carouselText">Movie Title</h3>
        </a>
      </div>
      
      <button id="prevBtn" class="carousel-btn prev-btn">&#10094;</button>
      <button id="nextBtn" class="carousel-btn next-btn">&#10095;</button>
    </div>

    <section class="trivia-section">
    <h2> Movie Master Quizz</h2>
    <p>Think you know your movies? Prove it!</p>

    <div id="trivia-card" class="trivia-card">
        <div class="trivia-header">
            <div class="stat-item">
                <span>Score:</span>
                <span id="current-score" class="stat-value">0</span>
            </div>
            <div class="stat-item">
                <span>High Score:</span>
                <span id="high-score" class="stat-value">0</span>
            </div>
        </div>

        <div class="question-container">
            <p id="trivia-question" class="question-text">
                Click "Start Game" to test your movie knowledge!
            </p>
        </div>

        <div id="options-container" class="options-grid">
            </div>

        <div id="trivia-feedback" class="trivia-feedback hidden">
            </div>

        <div class="trivia-controls">
            <button id="start-trivia-btn" class="main-trivia-btn">Start Game</button>
            <button id="next-question-btn" class="main-trivia-btn hidden">Next Question</button>
        </div>
    </div>
  </section>
    
  </main>

  <script src="https://code.jquery.com/jquery-3.7.1.min.js"></script>
  <script src="../../JavaScript/dashboard-logic.js"></script>
</body>
</html>
