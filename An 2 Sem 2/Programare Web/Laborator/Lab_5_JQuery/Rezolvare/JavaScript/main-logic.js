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

    // The master list
    const originalData = [
        { id: 1, title: "The Silence of the Lambs", director: "Jonathan Demme", year: 1991, genre: "Thriller", rating: 8.6, budget: "$19M", boxOffice: "$272M" },
        { id: 2, title: "Inception", director: "Christopher Nolan", year: 2010, genre: "Sci-Fi", rating: 8.8, budget: "$160M", boxOffice: "$839M" },
        { id: 3, title: "The Matrix", director: "The Wachowskis", year: 1999, genre: "Action", rating: 8.7, budget: "$63M", boxOffice: "$467M" },
        { id: 4, title: "Se7en", director: "David Fincher", year: 1995, genre: "Crime", rating: 8.6, budget: "$33M", boxOffice: "$327M" }
    ];

    classicData = [...originalData];
    verticalData = [...originalData];

    classicSortCol = "";
    classicAsc = true;
    verticalSortCol = "";
    verticalAsc = true;

    $classicTableBody = $("#classicTableBody");
    $verticalTable = $("#verticalTable");
    $classicHeaders = $("#classicTable th.sortable");

    // table rendering
    function renderClassicTable() {
        if (!$classicTableBody.length) return;
        
        $classicTableBody.empty(); 

        // $.each instead of .forEach
        $.each(classicData, function(index, movie) {
            const $row = $('<tr>').append(
                $('<td>').text(movie.id),
                $('<td>').text(movie.title),
                $('<td>').text(movie.director),
                $('<td>').text(movie.year),
                $('<td>').text(movie.genre),
                $('<td>').text(movie.rating),
                $('<td>').text(movie.budget),
                $('<td>').text(movie.boxOffice)
            );
            $classicTableBody.append($row);
        });
    }

    function renderVerticalTable() {
        if (!$verticalTable.length) return;
        $verticalTable.empty(); 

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

        $.each(rowsToBuild, function(i, rowInfo) {
            const $tr = $('<tr>');
            
            // Create header
            const $th = $('<th>')
                .text(rowInfo.label)
                .addClass("sortable vertical-header")
                .on("click", function() { sortData(rowInfo.key, true); });

            // Apply sorting arrows
            if (verticalSortCol === rowInfo.key) {
                $th.addClass(verticalAsc ? "asc" : "desc");
            }
            
            $tr.append($th);

            $.each(verticalData, function(j, movie) {
                $tr.append($('<td>').text(movie[rowInfo.key]));
            });
            
            $verticalTable.append($tr);
        });
    }

    // Sorting logic
    function sortData(columnKey, isVertical) {
        if (isVertical) {
            if (verticalSortCol === columnKey) {
                verticalAsc = !verticalAsc;
            } else {
                verticalSortCol = columnKey;
                verticalAsc = true;
            }

            verticalData.sort(function(a, b) {
                let valA = a[columnKey];
                let valB = b[columnKey];
                if (valA < valB) return verticalAsc ? -1 : 1;
                if (valA > valB) return verticalAsc ? 1 : -1;
                return 0;
            });
            renderVerticalTable();
        } else {
            if (classicSortCol === columnKey) {
                classicAsc = !classicAsc;
            } else {
                classicSortCol = columnKey;
                classicAsc = true;
            }

            classicData.sort(function(a, b) {
                let valA = a[columnKey];
                let valB = b[columnKey];
                if (valA < valB) return classicAsc ? -1 : 1;
                if (valA > valB) return classicAsc ? 1 : -1;
                return 0;
            });

            $classicHeaders.removeClass("asc desc");
            $classicHeaders.filter(function() {
                // .data('key') for data-key
                return $(this).data('key') === columnKey;
            }).addClass(classicAsc ? "asc" : "desc");

            renderClassicTable();
        }
    }

    $classicHeaders.on("click", function() {
        sortData($(this).data("key"), false);
    });

    // Initial draw
    renderClassicTable();
    renderVerticalTable();
    
    
    // collapsable lists
    $(".expandable").on("click", function(event) {
        $(this).toggleClass("active");
    });
});