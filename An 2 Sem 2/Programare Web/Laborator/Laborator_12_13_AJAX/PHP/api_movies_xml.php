<?php
require 'database/db_config.php';

// Tell the browser we are sending an xml document
header('Content-Type: text/xml; charset=utf-8');

$limit = isset($_GET['limit']) ? (int)$_GET['limit'] : 3;
$page = isset($_GET['page']) ? (int)$_GET['page'] : 1;
$offset = ($page - 1) * $limit;

try {
    $countStmt = $pdo_conn->query("SELECT COUNT(*) FROM movies");
    $totalRecords = $countStmt->fetchColumn();

    $stmt = $pdo_conn->prepare("SELECT * FROM movies LIMIT :limit OFFSET :offset");
    $stmt->bindValue(':limit', $limit, PDO::PARAM_INT);
    $stmt->bindValue(':offset', $offset, PDO::PARAM_INT);
    $stmt->execute();
    $movies = $stmt->fetchAll(PDO::FETCH_ASSOC);

    // Build xml string
    // We echo the XML declaration first
    echo '<?xml version="1.0" encoding="UTF-8"?>';
    echo '<response>';
    
    // Send the pagination metadata
    echo '<meta>';
    echo '<total>' . $totalRecords . '</total>';
    echo '<page>' . $page . '</page>';
    echo '<limit>' . $limit . '</limit>';
    echo '</meta>';

    // Send the movie data
    echo '<movies>';
    foreach ($movies as $movie) {
        echo '<movie>';
        echo '<id>' . $movie['id'] . '</id>';
        echo '<title>' . htmlspecialchars($movie['title']) . '</title>';
        echo '<director>' . htmlspecialchars($movie['director']) . '</director>';
        echo '<year>' . $movie['year'] . '</year>';
        echo '<genre>' . htmlspecialchars($movie['genre']) . '</genre>';
        echo '<rating>' . $movie['rating'] . '</rating>';
        echo '<budget>' . htmlspecialchars($movie['budget']) . '</budget>';
        echo '<box_office>' . htmlspecialchars($movie['box_office']) . '</box_office>';
        echo '</movie>';
    }
    echo '</movies>';
    echo '</response>';

} catch (PDOException $e) {
    echo '<?xml version="1.0" encoding="UTF-8"?><error>' . htmlspecialchars($e->getMessage()) . '</error>';
}
?>