<?php require '../auth_check.php'; ?>
<!DOCTYPE html>
<html lang="en-US">
<head>
  <title>IMDb 2</title>
  <meta charset="utf-8">
  <link rel="icon" type="image/x-icon" href="../../Images/favicon.ico">
  <link rel="stylesheet" href="../../CSS/style-responsive.css">
</head>
<body>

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
 
 <h2>Date despre filme (Clasic)</h2>
    
  <div class="table-responsive-wrapper">
    <table class="data-table" id="classicTable">
      <thead>
        <tr>
          <th class="sortable" data-key="id">ID</th>
          <th class="sortable" data-key="title">Titlu (Title)</th>
          <th class="sortable" data-key="director">Regizor (Director)</th>
          <th class="sortable" data-key="year">An (Year)</th>
          <th class="sortable" data-key="genre">Gen (Genre)</th>
          <th class="sortable" data-key="rating">Nota (Rating)</th>
          <th class="sortable" data-key="budget">Buget (Budget)</th>
          <th class="sortable" data-key="boxOffice">Încasări (Box Office)</th>
        </tr>
      </thead>
      <tbody id="classicTableBody">
      </tbody>
    </table>
  </div>

  <br><br>

  <h2>Date despre filme (Vertical)</h2>
  <div class="table-responsive-wrapper">
    <table class="data-table" id="verticalTable">
      </table>
  </div>
<script src="https://code.jquery.com/jquery-3.7.1.min.js"></script>
<script src="../../JavaScript/main-logic.js"></script>
</body>
</html>
