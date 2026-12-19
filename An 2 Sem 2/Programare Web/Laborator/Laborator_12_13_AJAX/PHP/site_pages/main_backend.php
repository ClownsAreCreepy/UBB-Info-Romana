<?php 
require '../auth_check.php'; 
require '../database/db_config.php';
$limit = isset($_GET['limit']) ? max(1, (int)$_GET['limit']) : 3;
$page = isset($_GET['page']) ? max(1, (int)$_GET['page']) : 1;

try {
    $countStmt = $pdo_conn->query("SELECT COUNT(*) FROM movies");
    $totalRecords = $countStmt->fetchColumn();
    
    $totalPages = max(1, ceil($totalRecords / $limit));
    
    if ($page > $totalPages) {
        $page = $totalPages;
    }
    
   $offset = ($page - 1) * $limit;
    
    $stmt = $pdo_conn->prepare("SELECT * FROM movies LIMIT :limit OFFSET :offset");
    $stmt->bindValue(':limit', $limit, PDO::PARAM_INT);
    $stmt->bindValue(':offset', $offset, PDO::PARAM_INT);
    $stmt->execute();
    $backendMovies = $stmt->fetchAll(PDO::FETCH_ASSOC);

} catch (PDOException $e) {
    die("Database error: " . $e->getMessage());
}
?>
<!DOCTYPE html>
<html lang="en-US">
<head>
  <title>IMDb 2</title>
  <meta charset="utf-8">
  <link rel="icon" type="image/x-icon" href="../../Images/favicon.ico">
  <link rel="stylesheet" href="../../CSS/style-responsive.css">
  <style>
      .btn-link {
          display: inline-block; padding: 5px 10px; background-color: #f5c518; 
          color: #121212; text-decoration: none; border-radius: 4px; font-weight: bold;
      }
      .btn-link.disabled {
          background-color: #555; color: #888; pointer-events: none; cursor: default;
      }
  </style>
</head>
<body>
  <!-- AJAX: BACKEND -->
  <nav class="main-menu">
    <ul>
      <li><a href="../logout.php">Logout</a></li>
      <li><a href="dashboard.php">Diverse</a></li>
      <li><a href="sprites.php">Alte Platforme</a></li>
      <?php if (isset($_SESSION['role']) && $_SESSION['role'] === 'admin'): ?>
        <li style="border: 1px solid #f5c518;">
            <a href="admin_panel.php" style="color: #f5c518;">admin panel</a>
        </li>
      <?php endif; ?>
    </ul>
  </nav>


 <div>
   <h1>Welcome to IMDb 2</h1>
   <h2>Movie of the day: <b> The Silence of the Lambs </b></h2>
   <h3>I really <span>like</span> this movie it's a good movie.</h3>
   <h4>It was made in the year of our Lord <strong>1991</strong>.</h4>
   <h5>It's a Psychological Thriller.</h5>
   <h6>
     <a href="https://www.imdb.com/title/tt0102926/?ref_=chttp_t_22" target="_blank"   title="Go to IMDb">The actual IMDb page</a>
   </h6>
 </div>

 <div>
   <table>
     <tr>
       <th colspan="2">Important Movie Information</th>
     </tr>
     <tr>
       <td rowspan="2">
         <img src="../../Images/poster.jpg" alt="Movie Poster" width="300" height="450">
       </td>
       <td>
         <table>
           <tr>
             <th colspan="2">Main Cast</th>
           </tr>
           <tr>
             <td>Actor</td>
             <td>Role</td>
           </tr>
           <tr>
             <td>Jodie Foster</td>
             <td>Clarice Starling</td>
           </tr>
           <tr>
             <td>Anthony Hopkins</td>
             <td>Dr. Hannibal Lecter</td>
           </tr>
           <tr>
             <td>Scott Glenn</td>
             <td>Jack Crawford</td>
           </tr>
           <tr>
             <td>Ted Levine</td>
             <td>Jame Gumb</td>
           </tr>
         </table>
       </td>
     </tr>
     <tr>
       <td> 
         <table>
           <tr>
             <th colspan="2">Bonus Movie Information</th>
           </tr>
           <tr>
             <td>Budget</td>
             <td>Box Office</td>
           </tr>
           <tr>
             <td>$19,000,000</td>
             <td>$130,742,922</td>
           </tr>
         </table>
       </td>
     </tr>
   </table>
 </div>

 <h3>Other movies i like that are like this one</h3>
  <ul class="collapsible-list">
   <li>Se7en</li>
   <li>Prisoners</li>
   <li>Pulp Fiction</li>
   <li class="expandable">The Matrix
     <ul>
       <li>1</li>
       <li>And 2</li>
       <li>3 isn't that good</li>
     </ul>
   </li>
 </ul>

 <br><br>
  
 <h3>My top 3 trilogies (along with their movies ranked)</h3>
 <ol class="collapsible-list">
   <li class="expandable">The Lord of the Ring
     <ol type="I">
       <li>1</li>
       <li>3</li>
       <li>2</li>
     </ol>
   </li>
   <li class="expandable">Star Wars
     <ol type="i" start="4">
       <li>5</li>
       <li>4</li>
       <li>6</li>
     </ol>
   </li>
   <li class="expandable">Back to the future
     <ol type="A" start="7">
       <li>1</li>
       <li>2</li>
       <li>3</li>
     </ol>
   </li>
 </ol>
 
 <div>
   <h2>Leave a review for the movie of the day</h2>
   <form id="reviewForm" action="#">
     <fieldset>
       <legend>Your opinion:</legend><br>

       <label>Mandatory Detailed review:</label><br>
       <textarea id="reviewText" rows="5" cols="40"></textarea>
       
       <label>Date of the viewing:</label>
       <input type="date" id="watchDate"><br><br>

       <label>Grade (1-10):</label>
       <input type="number" id="movieRating" min="1" max="10"><br><br>

       <label>Favorite character:</label>
       <select id="favCharacter">
         <option value="">-- Choose a character --</option>
         <option value="clarice">Clarice Starling</option>
         <option value="hannibal">Dr. Hannibal Lecter</option>
         <option value="buffalo">Buffalo Bill</option>
         <option value="crawford">Jack Crawford</option>
       </select><br><br>

       <br>

       <input type="submit" value="Send Review">
     </fieldset>
   </form>
 </div>
 
<h2>Date despre filme <strong>(Backend)</strong></h2>
 
  <div style="margin-bottom: 10px; display: flex; align-items: center;">
    
    <form method="GET" action="main_backend.php" style="margin-right: 15px;">
        <label>Filme pe pagină:</label>
        <input type="number" name="limit" value="<?php echo $limit; ?>" min="1" max="10" style="width: 50px;">
        <input type="hidden" name="page" value="1"> <button type="submit">Update</button>
    </form>
    
    <a href="?page=<?php echo $page - 1; ?>&limit=<?php echo $limit; ?>" 
       class="btn-link <?php echo ($page <= 1) ? 'disabled' : ''; ?>">
       Previous
    </a>
    
    <a href="?page=<?php echo $page + 1; ?>&limit=<?php echo $limit; ?>" 
       class="btn-link <?php echo ($page >= $totalPages) ? 'disabled' : ''; ?>" 
       style="margin-left: 10px;">
       Next
    </a>

    <span style="margin-left: 15px; font-weight: bold;">
        Pagina <?php echo $page; ?> din <?php echo $totalPages; ?>
    </span>
  </div>
    
  <div class="table-responsive-wrapper">
    <table class="data-table" id="phpTable">
      <thead>
        <tr>
          <th>ID</th>
          <th>Titlu</th>
          <th>Regizor</th>
          <th>An</th>
          <th>Gen</th>
          <th>Nota</th>
          <th>Buget</th>
          <th>Încasări</th>
        </tr>
      </thead>
      <tbody>
         <?php foreach ($backendMovies as $movie): ?>
            <tr>
                <td><?php echo $movie['id']; ?></td>
                <td><?php echo htmlspecialchars($movie['title']); ?></td>
                <td><?php echo htmlspecialchars($movie['director']); ?></td>
                <td><?php echo $movie['year']; ?></td>
                <td><?php echo htmlspecialchars($movie['genre']); ?></td>
                <td><?php echo $movie['rating']; ?></td>
                <td><?php echo htmlspecialchars($movie['budget']); ?></td>
                <td><?php echo htmlspecialchars($movie['box_office']); ?></td>
            </tr>
         <?php endforeach; ?>
      </tbody>
    </table>
  </div>
  <br><br>
  <script src="https://code.jquery.com/jquery-3.7.1.min.js"></script>
  <script src="../../JavaScript/main_json-logic.js"></script>
</body>
</html>