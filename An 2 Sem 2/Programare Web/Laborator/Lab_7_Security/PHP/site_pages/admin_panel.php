<?php
require '../admin_check.php';
require '../database/db_config.php';

// Get all users with pdo
try {
    $stmt = $pdo_conn->query("SELECT id, username, role FROM users");
    $allUsers = $stmt->fetchAll(PDO::FETCH_ASSOC);
} catch (PDOException $e) {
    die("Error: " . $e->getMessage());
}
?>

<!DOCTYPE html>
<html lang="en-US">
<head>
  <title>IMDb 2 - Admin Panel</title>
  <link rel="stylesheet" href="../../CSS/style-responsive.css">
</head>
<body>
  <h1>Admin Control Center</h1>
  <p>Welcome <?php echo $_SESSION['username']; ?>.</p>
  
  <table border="1" style="width:100%; background-color:#1e1e1e; color:white;">
    <thead>
      <tr>
        <th>ID</th>
        <th>Username</th>
        <th>Role</th>
      </tr>
    </thead>
    <tbody>
      <?php foreach ($allUsers as $u): ?>
        <tr>
          <td><?php echo $u['id']; ?></td>
          <td><?php echo $u['username']; ?></td>
          <td><b><?php echo $u['role']; ?></b></td>
        </tr>
      <?php endforeach; ?>
    </tbody>
  </table>
  
  <br>
  <a href="main.php" style="color:#f5c518;">Back to Home</a>
</body>
</html>