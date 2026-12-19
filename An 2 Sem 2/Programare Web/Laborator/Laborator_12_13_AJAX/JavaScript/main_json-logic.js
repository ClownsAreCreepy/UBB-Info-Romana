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

document.addEventListener("DOMContentLoaded", function() {

let currentPage = 1;
    
    const btnPrev = document.getElementById("btnPrev");
    const btnNext = document.getElementById("btnNext");
    const kInput = document.getElementById("kInput");
    const tableBody = document.getElementById("ajaxTableBody");
    const pageIndicator = document.getElementById("pageIndicator");

    function fetchMovies() {
        const k = parseInt(kInput.value) || 3; // Get how many movies per page

        // The AJAX Call
        fetch(`../api_movies_json.php?page=${currentPage}&limit=${k}`)
            .then(response => {
                // If server drops or Wi-Fi dies
                if (!response.ok) {
                    throw new Error("Network offline or server crashed.");
                }
                return response.json();
            })
            .then(data => {
                if(data.error) {
                    alert("Database Error: " + data.error);
                    return;
                }
                
                // If all is ok, draw the table and update the buttons
                renderTable(data.data);
                updateControls(data.total, k);
            })
            .catch(error => {
                // User-friendly error message
                alert("Error: Details: " + error.message);
            });
    }

    // Function to draw the HTML rows
    function renderTable(movies) {
        tableBody.innerHTML = ""; // Clear out the old movies
        
        movies.forEach(movie => {
            const tr = document.createElement("tr");
            tr.innerHTML = `
                <td>${movie.id}</td>
                <td>${movie.title}</td>
                <td>${movie.director}</td>
                <td>${movie.year}</td>
                <td>${movie.genre}</td>
                <td>${movie.rating}</td>
                <td>${movie.budget}</td>
                <td>${movie.box_office}</td>
            `;
            tableBody.appendChild(tr);
        });
    }

    // Function to modify buttons based on limits
    function updateControls(totalRecords, limit) {
        const totalPages = Math.ceil(totalRecords / limit);
        pageIndicator.textContent = ` Pagina ${currentPage} din ${totalPages} `;

        btnPrev.disabled = (currentPage <= 1);
        
        btnNext.disabled = (currentPage >= totalPages);
    }

    btnPrev.addEventListener("click", function() {
        if (currentPage > 1) {
            currentPage--;
            fetchMovies();
        }
    });

    btnNext.addEventListener("click", function() {
        currentPage++;
        fetchMovies();
    });

    kInput.addEventListener("change", function() {
        currentPage = 1;
        fetchMovies();
    });

    fetchMovies();
});