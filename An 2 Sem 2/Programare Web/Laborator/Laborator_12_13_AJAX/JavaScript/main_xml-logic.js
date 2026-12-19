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

    function fetchMoviesXML() {
        const k = parseInt(kInput.value) || 3; 

        // Pointing to the new xml endpoint
        fetch(`../api_movies_xml.php?page=${currentPage}&limit=${k}`)
            .then(response => {
                if (!response.ok) {
                    throw new Error("Network offline or server crashed.");
                }
                // We read the response as raw text
                return response.text(); 
            })
            .then(str => {
                // We use DOMParser to turn the raw text into a searchable xml document tree
                const parser = new DOMParser();
                const xmlDoc = parser.parseFromString(str, "application/xml");

                if (xmlDoc.getElementsByTagName("error").length > 0) {
                    alert("Database Error: " + xmlDoc.getElementsByTagName("error")[0].textContent);
                    return;
                }
                
                const totalRecords = parseInt(xmlDoc.getElementsByTagName("total")[0].textContent);
                
                const movies = xmlDoc.getElementsByTagName("movie");

                renderTableFromXML(movies);
                updateControls(totalRecords, k);
            })
            .catch(error => {
                alert("Error! Details: " + error.message);
            });
    }

    // Function to draw html rows by manually digging through xml tags
    function renderTableFromXML(moviesList) {
        tableBody.innerHTML = ""; 
        
        // Convert the xml nodelist into a standard javascript array so we can loop over it
        Array.from(moviesList).forEach(movieNode => {
            
            // Extract the text content of each child tag manually
            const id = movieNode.getElementsByTagName("id")[0].textContent;
            const title = movieNode.getElementsByTagName("title")[0].textContent;
            const director = movieNode.getElementsByTagName("director")[0].textContent;
            const year = movieNode.getElementsByTagName("year")[0].textContent;
            const genre = movieNode.getElementsByTagName("genre")[0].textContent;
            const rating = movieNode.getElementsByTagName("rating")[0].textContent;
            const budget = movieNode.getElementsByTagName("budget")[0].textContent;
            const boxOffice = movieNode.getElementsByTagName("box_office")[0].textContent;

            const tr = document.createElement("tr");
            tr.innerHTML = `
                <td>${id}</td>
                <td>${title}</td>
                <td>${director}</td>
                <td>${year}</td>
                <td>${genre}</td>
                <td>${rating}</td>
                <td>${budget}</td>
                <td>${boxOffice}</td>
            `;
            tableBody.appendChild(tr);
        });
    }

    function updateControls(totalRecords, limit) {
        const totalPages = Math.ceil(totalRecords / limit);
        pageIndicator.textContent = ` Pagina ${currentPage} din ${totalPages} `;

        btnPrev.disabled = (currentPage <= 1);
        btnNext.disabled = (currentPage >= totalPages);
    }

    btnPrev.addEventListener("click", function() {
        if (currentPage > 1) {
            currentPage--;
            fetchMoviesXML();
        }
    });

    btnNext.addEventListener("click", function() {
        currentPage++;
        fetchMoviesXML();
    });

    kInput.addEventListener("change", function() {
        currentPage = 1;
        fetchMoviesXML();
    });

    fetchMoviesXML();
});