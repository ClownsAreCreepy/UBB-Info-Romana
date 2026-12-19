<?php
require '../admin_check.php';
require '../database/db_config.php';

try {
    $stmt = $pdo_conn->query("SELECT id, username, role FROM users");
    $allUsers = $stmt->fetchAll(PDO::FETCH_ASSOC);
} catch (PDOException $e) {
    die("Error fetching dashboard statistics: " . $e->getMessage());
}
?>

<!DOCTYPE html>
<html lang="en-US">
<head>
  <title>IMDb 2 - Admin Control Center (Vanilla AJAX)</title>
  <link rel="stylesheet" href="../../CSS/style-responsive.css">
  <style>
      /* Smooth admin editing wrapper layout styles */
      .admin-edit-card {
          background-color: #1e1e1e;
          border: 2px solid #f5c518;
          border-radius: 8px;
          padding: 20px;
          margin-bottom: 30px;
          color: white;
          max-width: 500px;
      }
      .admin-edit-card h3 {
          margin-top: 0;
          color: #f5c518;
          border-bottom: 1px solid #333;
          padding-bottom: 10px;
      }
      .form-group {
          margin-bottom: 15px;
      }
      .form-group label {
          display: block;
          margin-bottom: 5px;
          font-weight: bold;
      }
      .form-group input, .form-group select {
          width: 100%;
          padding: 8px;
          border-radius: 4px;
          border: 1px solid #444;
          background-color: #121212;
          color: white;
          box-sizing: border-box;
      }
      .save-btn {
          background-color: #f5c518;
          color: #121212;
          font-weight: bold;
          padding: 10px 20px;
          border: none;
          border-radius: 4px;
          cursor: pointer;
      }
      .save-btn:disabled {
          background-color: #555;
          color: #888;
          cursor: not-allowed;
      }
  </style>
</head>
<body>
  <h1>Admin Control Center</h1>  
  <div class="admin-edit-card">
      <h3>Profile Editor <strong>(JavaScript)</strong></h3>
      <form id="liveEditorForm">
          
          <input type="hidden" id="editCsrfToken" value="<?php echo $_SESSION['csrf_token']; ?>">

          <div class="form-group">
              <label for="userSelect">Pick an ID:</label>
              <select id="userSelect">
                  <option value="">-- Selectează un ID --</option>
                  <?php foreach ($allUsers as $u): ?>
                      <option value="<?php echo $u['id']; ?>">ID: <?php echo $u['id']; ?> (<?php echo htmlspecialchars($u['username']); ?>)</option>
                  <?php endforeach; ?>
              </select>
          </div>

          <div class="form-group">
              <label for="editUsername">Username:</label>
              <input type="text" id="editUsername" placeholder="Selectează un utilizator mai sus..." disabled>
          </div>

          <div class="form-group">
              <label for="editRole">Rol:</label>
              <select id="editRole" disabled>
                  <option value="user">User</option>
                  <option value="admin">Admin</option>
              </select>
          </div>

          <button type="button" id="btnSaveUser" class="save-btn" disabled>Save Changes</button>
      </form>
  </div>
  <h2>Users</h2>
  <table border="1" style="width:100%; background-color:#1e1e1e; color:white; border-collapse: collapse;">
    <thead>
      <tr style="background-color: #333;">
        <th style="padding: 10px;">ID</th>
        <th>Username</th>
        <th>Role</th>
      </tr>
    </thead>
    <tbody>
      <?php foreach ($allUsers as $u): ?>
        <tr id="user-row-<?php echo $u['id']; ?>" style="text-align: center;">
          
          <td style="padding: 10px;"><?php echo $u['id']; ?></td>
          
          <td class="col-username"><?php echo htmlspecialchars($u['username']); ?></td>
          <td class="col-role"><b><?php echo htmlspecialchars($u['role']); ?></b></td>
        </tr>
      <?php endforeach; ?>
    </tbody>
  </table>
  
  <br>
  <a href="main.php" style="color:#f5c518; text-decoration: none; font-weight: bold;">← Back to Home</a>

  <!-- script src="../../JavaScript/admin_js-logic.js"></script> -->
  <script src="https://code.jquery.com/jquery-3.7.1.min.js"></script>
  <script src="../../JavaScript/admin_jQuery-logic.js"></script>
</body>
</html>