document.addEventListener("DOMContentLoaded", function() {

    // ==========================================
    // 1. FORM VALIDATION (Review Form)
    // ==========================================
    function validateInput(inputElement, hasError) {
        if (hasError) {
            inputElement.classList.add("error-border");
            return false; 
        } else {
            inputElement.classList.remove("error-border");
            return true; 
        }
    }

    const reviewForm = document.getElementById("reviewForm");
    const watchDate = document.getElementById("watchDate");
    const movieRating = document.getElementById("movieRating");
    const favCharacter = document.getElementById("favCharacter");
    const reviewText = document.getElementById("reviewText");

    if (reviewForm) {
        reviewForm.addEventListener("submit", function(event) {
            let isFormValid = true;

            if (!validateInput(watchDate, watchDate.value === "")) isFormValid = false;
            if (!validateInput(favCharacter, favCharacter.value === "")) isFormValid = false;
            if (!validateInput(reviewText, reviewText.value.trim() === "")) isFormValid = false;

            const ratingValue = parseInt(movieRating.value);
            const isRatingWrong = isNaN(ratingValue) || ratingValue < 1 || ratingValue > 10;
            if (!validateInput(movieRating, isRatingWrong)) isFormValid = false;

            if (isFormValid === false) {
                event.preventDefault();
                alert("Please fill in all the data necessary for submission!");
            } else {
                event.preventDefault(); 
                alert("Recenzie trimisă cu succes! Mulțumim.");
            }
        });
    }

    // ==========================================
    // 2. DATA SETUP (Independent Arrays)
    // ==========================================
    
    // The master list
    const originalData = [
        { id: 1, title: "The Silence of the Lambs", director: "Jonathan Demme", year: 1991, genre: "Thriller", rating: 8.6, budget: "$19M", boxOffice: "$272M" },
        { id: 2, title: "Inception", director: "Christopher Nolan", year: 2010, genre: "Sci-Fi", rating: 8.8, budget: "$160M", boxOffice: "$839M" },
        { id: 3, title: "The Matrix", director: "The Wachowskis", year: 1999, genre: "Action", rating: 8.7, budget: "$63M", boxOffice: "$467M" },
        { id: 4, title: "Se7en", director: "David Fincher", year: 1995, genre: "Crime", rating: 8.6, budget: "$33M", boxOffice: "$327M" }
    ];

    // Create two separate copies using the spread operator [...]
    let classicData = [...originalData];
    let verticalData = [...originalData];

    // Track sorting state for each table independently
    let classicSortCol = "";
    let classicAsc = true;
    let verticalSortCol = "";
    let verticalAsc = true;

    const classicTableBody = document.getElementById("classicTableBody");
    const verticalTable = document.getElementById("verticalTable");
    const classicHeaders = document.querySelectorAll("#classicTable th.sortable");

    // ==========================================
    // 3. TABLE RENDERING
    // ==========================================

    function renderClassicTable() {
        if (!classicTableBody) return;
        classicTableBody.innerHTML = ""; 

        classicData.forEach(movie => {
            const row = document.createElement("tr");
            row.innerHTML = `
                <td>${movie.id}</td>
                <td>${movie.title}</td>
                <td>${movie.director}</td>
                <td>${movie.year}</td>
                <td>${movie.genre}</td>
                <td>${movie.rating}</td>
                <td>${movie.budget}</td>
                <td>${movie.boxOffice}</td>
            `;
            classicTableBody.appendChild(row);
        });
    }

    function renderVerticalTable() {
        if (!verticalTable) return;
        verticalTable.innerHTML = ""; 

        const rowsToBuild = [
            { key: "id", label: "ID" },
            { key: "title", label: "Titlu" },
            { key: "director", label: "Regizor" },
            { key: "year", label: "An" },
            { key: "genre", label: "Gen" },
            { key: "rating", label: "Nota" },
            { key: "budget", label: "Buget" },
            { key: "boxOffice", label: "Încasări" }
        ];

        rowsToBuild.forEach(rowInfo => {
            const tr = document.createElement("tr");
            const th = document.createElement("th");
            th.textContent = rowInfo.label;
            th.classList.add("sortable", "vertical-header");
            
            // Apply arrows to vertical header
            if (verticalSortCol === rowInfo.key) {
                th.classList.add(verticalAsc ? "asc" : "desc");
            }
            
            th.addEventListener("click", () => sortData(rowInfo.key, true));
            tr.appendChild(th);

            verticalData.forEach(movie => {
                const td = document.createElement("td");
                td.textContent = movie[rowInfo.key];
                tr.appendChild(td);
            });
            verticalTable.appendChild(tr);
        });
    }

    // ==========================================
    // 4. INDEPENDENT SORTING LOGIC
    // ==========================================

    function sortData(columnKey, isVertical) {
        if (isVertical) {
            // Logic for Vertical Table
            if (verticalSortCol === columnKey) {
                verticalAsc = !verticalAsc;
            } else {
                verticalSortCol = columnKey;
                verticalAsc = true;
            }

            verticalData.sort((a, b) => {
                let valA = a[columnKey];
                let valB = b[columnKey];
                if (valA < valB) return verticalAsc ? -1 : 1;
                if (valA > valB) return verticalAsc ? 1 : -1;
                return 0;
            });
            renderVerticalTable();
        } else {
            // Logic for Classic Table
            if (classicSortCol === columnKey) {
                classicAsc = !classicAsc;
            } else {
                classicSortCol = columnKey;
                classicAsc = true;
            }

            classicData.sort((a, b) => {
                let valA = a[columnKey];
                let valB = b[columnKey];
                if (valA < valB) return classicAsc ? -1 : 1;
                if (valA > valB) return classicAsc ? 1 : -1;
                return 0;
            });

            // Update Classic Arrows
            classicHeaders.forEach(header => {
                header.classList.remove("asc", "desc");
                if (header.dataset.key === columnKey) {
                    header.classList.add(classicAsc ? "asc" : "desc");
                }
            });
            renderClassicTable();
        }
    }

    // Add listeners for classic headers
    classicHeaders.forEach(header => {
        header.addEventListener("click", () => {
            sortData(header.dataset.key, false);
        });
    });

    // Initial draw
    renderClassicTable();
    renderVerticalTable();
    
    // ==========================================
    // 5. COLLAPSIBLE LISTS
    // ==========================================
    const expandableItems = document.querySelectorAll(".expandable");

    expandableItems.forEach(item => {
        item.addEventListener("click", function(event) {
            event.stopPropagation();
            this.classList.toggle("active");
        });
    });
});