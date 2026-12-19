<?php
if (!session_id()) { session_start(); }
require 'db_config.php';

require_once 'botdetect.php'; 

$LoginCaptcha = new Captcha("LoginCaptcha");
$LoginCaptcha->UserInputID = "captchaCode"; 

// Check if the form was submitted
if ($_SERVER["REQUEST_METHOD"] == "POST") {
    $user = $_POST['username'];
    $pass = $_POST['password'];
    $captchaCode = $_POST['captchaCode'];

    $isHuman = $LoginCaptcha->Validate($captchaCode);

    if (!$isHuman) {
        $error = "Captcha is incorrect";
    } else {
        $stmt = $mysqli_conn->prepare("SELECT id, password, role FROM users WHERE username = ?");
        $stmt->bind_param("s", $user);
        $stmt->execute();
        $result = $stmt->get_result();

        if ($row = $result->fetch_assoc()) {
            if (password_verify($pass, $row['password'])) {
                // success
                $_SESSION['user_id'] = $row['id'];
                $_SESSION['username'] = $user;
                $_SESSION['role'] = $row['role'];

                // remember me
                if (isset($_POST['remember'])) {
                    $token = bin2hex(random_bytes(16));
                    $update_stmt = $mysqli_conn->prepare("UPDATE users SET remember_token = ? WHERE id = ?");
                    $update_stmt->bind_param("si", $token, $row['id']);
                    $update_stmt->execute();
                    setcookie('remember_me', $token, time() + (3600 * 24 * 30), "/"); 
                }

                header("Location: main.php");
                exit();
            } else {
                $error = "Incorrect password!";
            }
        } else {
            $error = "User not found!";
        }
    }
}
?>

<!DOCTYPE html>
<html lang="en-US">
<head>
  <title>IMDb 2 - Login</title>
  <meta charset="utf-8">
  <link rel="icon" type="image/x-icon" href="../Images/favicon.ico">
  <link rel="stylesheet" href="../CSS/style-horizontal.css">
  <link type="text/css" rel="stylesheet" href="<?php echo CaptchaUrls::LayoutStylesheetUrl(); ?>" />
</head>
<body>

  <h1>Loghează-te în IMDb 2!</h1>
    
  <form id="loginForm" method="POST"> 
    <fieldset>
      <legend>Credențiale:</legend>
      
      <?php if(isset($error)) echo "<p style='color:red;'><b>$error</b></p>"; ?>

      <label>Username:</label>
      <input type="text" name="username" required><br><br>
      
      <label>Parolă:</label>
      <input type="password" name="password" required><br><br>

      <label>Ești om? Introdu codul de mai jos:</label><br>
      <?php echo $LoginCaptcha->Html(); ?>
      <input type="text" name="captchaCode" id="captchaCode" required><br><br>
      
      <input type="checkbox" name="remember" id="Remember">
      <label for="Remember">Ține-mă minte!</label><br><br>
      
      <input type="submit" value="Log in">
    </fieldset>
  </form>
  
  <br><br>
  <p>Or, if you don't have an account</p>
  <br><br>
  
  <h1>Crează cont pentru IMDb 2!</h1>
  
  <form id="signupForm" action="Main.html">
    <fieldset>
      <legend>Credențiale:</legend>
      <label>Prenume:</label>
      <input type="text" value="John" readonly><br><br>
        
      <label>Nume:</label>
      <input type="text" value="Doe" id="lastName"><br><br>

      <label>Vârstă:</label>
      <input type="number" step="3" max="90" min="9" id="ageInput"><br><br>
      
      <label>Gen:</label>
      <select id="genderSelect">
        <option value="barbat" selected>Bărbat</option>
        <option value="femeie">Femeie</option>
        <option value="non-binar">Non-binar</option>
        <option value="ascuns">Prefer să nu zic</option>
      </select><br><br>
          
      <label>Nume de utilizator:</label>
      <input type="text" id="username"><br><br>

      <label>E-mail:</label>
      <input type="text" id="email"><br><br>

      <label>Parolă:</label>
      <input type="password" size=50 maxlength=50 id="password"><br><br>
          
      <label>De ce îți plac filmele?</label><br>
      <textarea rows="10" cols="30" id="feedback">Mă fac să râd</textarea><br><br>
          
      <label>Preferi filmele sau serialele?(Trebuie aleasă doar una!)</label><br>
      <input type="radio" name="pref" value="filme">
      <label>Filme</label>
      <input type="radio" name="pref" value="seriale">
      <label>Seriale</label><br><br>
                   
      <label>Ce tipuri de filme îți plac?</label><br>
      <select size="4" multiple id="movieSelect">
        <option>Acțiune</option>
        <option>Comedie</option>
        <option>Horror</option>
        <option>Thriller</option>
        <option id="romanticOption">Romantic</option>
        <option>Aventura</option>
        <option>Musical</option>
      </select><br><br>
          
      <input type="checkbox">
      <label>Ține-mă minte!</label><br><br>
          
      <input type="checkbox" disabled>
      <label>Termenii și condițiile (Indisponibil)</label><br><br>
          
      <input type="submit" value="Sign in">
    </fieldset>
  </form>  
  
  <script src="https://code.jquery.com/jquery-3.7.1.min.js"></script>
  <script src="../JavaScript/login-logic.js"></script>
</body>

</html>

