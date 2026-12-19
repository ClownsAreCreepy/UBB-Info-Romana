<?php
require 'database/db_config.php';

// Tell the browser we are sending JSON data
header('Content-Type: application/json');

// Get the limit and the current page from the URL 
// Default to 3 movies per page
$limit = isset($_GET['limit']) ? (int)$_GET['limit'] : 3;
$page = isset($_GET['page']) ? (int)$_GET['page'] : 1;

// Calculate where to start pulling data
$offset = ($page - 1) * $limit;

try {
    // Get the total number of movies
    $countStmt = $pdo_conn->query("SELECT COUNT(*) FROM movies");
    $totalRecords = $countStmt->fetchColumn();

    // Fetch only the specific k movies for this page
    $stmt = $pdo_conn->prepare("SELECT * FROM movies LIMIT :limit OFFSET :offset");
    $stmt->bindValue(':limit', $limit, PDO::PARAM_INT);
    $stmt->bindValue(':offset', $offset, PDO::PARAM_INT);
    $stmt->execute();
    $movies = $stmt->fetchAll(PDO::FETCH_ASSOC);

    // Package it all up in an array and spit it out as a JSON string
    echo json_encode([
        'total' => $totalRecords,
        'page' => $page,
        'limit' => $limit,
        'data' => $movies
    ]);

} catch (PDOException $e) {
    echo json_encode(['error' => $e->getMessage()]);
}
?>