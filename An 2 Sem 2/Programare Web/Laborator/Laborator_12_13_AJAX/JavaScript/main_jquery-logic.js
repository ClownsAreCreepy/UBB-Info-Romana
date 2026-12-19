$(function() {

    // Form validation
    // Helper for red border
    function validateInput($el, hasError) {
        $el.toggleClass("error-border", hasError);
        return !hasError;
    }

    const $reviewForm = $("#reviewForm");
    const $watchDate = $("#watchDate");
    const $movieRating = $("#movieRating");
    const $favCharacter = $("#favCharacter");
    const $reviewText = $("#reviewText");

    $reviewForm.on("submit", function(event) {
        let isFormValid = true;

        if (!validateInput($watchDate, $watchDate.val() === "")) isFormValid = false;
        if (!validateInput($favCharacter, $favCharacter.val() === "")) isFormValid = false;
        if (!validateInput($reviewText, $.trim($reviewText.val()) === "")) isFormValid = false;

        const ratingValue = parseInt($movieRating.val());
        const isRatingWrong = isNaN(ratingValue) || ratingValue < 1 || ratingValue > 10;
        if (!validateInput($movieRating, isRatingWrong)) isFormValid = false;

        if (!isFormValid) {
            event.preventDefault();
            alert("Please fill in all the data necessary for submission!");
        } else {
            event.preventDefault();
            alert("Recenzie trimisă cu succes! Mulțumim.");
        }
    });
});

$(function() {
    
    let currentPage = 1;
    
    const $btnPrev = $("#btnPrev");
    const $btnNext = $("#btnNext");
    const $kInput = $("#kInput");
    const $tableBody = $("#ajaxTableBody");
    const $pageIndicator = $("#pageIndicator");

    function fetchMoviesJQuery() {
        const k = parseInt($kInput.val()) || 3;

        $.ajax({
            url: '../api_movies_json.php',
            type: 'GET',
            data: { 
                page: currentPage, 
                limit: k 
            },
            dataType: 'json',
            success: function(response) {
                if (response.error) {
                    alert("Database Error: " + response.error);
                    return;
                }
                
                renderTableJQuery(response.data);
                updateControlsJQuery(response.total, k);
            },
            error: function(xhr, status, error) {
                alert("Error! Details: " + error);
            }
        });
    }

    // Function to draw html rows
    function renderTableJQuery(movies) {
        $tableBody.empty();
        $.each(movies, function(index, movie) {
            const $tr = $("<tr>").append(
                $("<td>").text(movie.id),
                $("<td>").text(movie.title),
                $("<td>").text(movie.director),
                $("<td>").text(movie.year),
                $("<td>").text(movie.genre),
                $("<td>").text(movie.rating),
                $("<td>").text(movie.budget),
                $("<td>").text(movie.box_office)
            );
            $tableBody.append($tr);
        });
    }

    function updateControlsJQuery(totalRecords, limit) {
        const totalPages = Math.ceil(totalRecords / limit);
        $pageIndicator.text(` Pagina ${currentPage} din ${totalPages} `);

        // prop to flip boolean attributes
        $btnPrev.prop("disabled", currentPage <= 1);
        $btnNext.prop("disabled", currentPage >= totalPages);
    }

    // Click Listeners
    $btnPrev.on("click", function() {
        if (currentPage > 1) {
            currentPage--;
            fetchMoviesJQuery();
        }
    });

    $btnNext.on("click", function() {
        currentPage++;
        fetchMoviesJQuery();
    });

    $kInput.on("change", function() {
        currentPage = 1;
        fetchMoviesJQuery();
    });

    fetchMoviesJQuery();
});