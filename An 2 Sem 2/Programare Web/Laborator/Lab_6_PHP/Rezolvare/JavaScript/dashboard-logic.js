$(function() { 

    // Carousel
    const movies = [
        {
            link: "https://www.imdb.com/title/tt0468569/",
            text: "The Dark Knight",
            image: "url('https://images.unsplash.com/photo-1509347528160-9a9e33742cdb?auto=format&fit=crop&w=1000&q=80')" 
        },
        {
            link: "https://www.imdb.com/title/tt0111161/",
            text: "The Shawshank Redemption",
            image: "url('https://pixel.disco.nowtv.com/pcms/27df1758-e3c8-11ef-ac8d-c3c5d7d64510/LAND_16_9?proposition=NOWOTT&language=en-GB&versionId=adf49c5c-bc20-5062-a1de-803adc6f08da')"
        },
        {
            link: "https://www.imdb.com/title/tt0133093/",
            text: "The Matrix",
            image: "url('https://images.unsplash.com/photo-1526374965328-7f61d4dc18c5?auto=format&fit=crop&w=1000&q=80')"
        },
        {
            link: "https://www.imdb.com/title/tt0109830/",
            text: "Se7en",
            image: "url('https://images4.alphacoders.com/110/thumb-1920-1101480.jpg')"
        }
    ];

    let currentIndex = 0;

    const $slide = $("#carouselSlide");
    const $link = $("#carouselLink");
    const $text = $("#carouselText");
    const $prevBtn = $("#prevBtn");
    const $nextBtn = $("#nextBtn");


    // functie pentru actualizarea slide-ului
    function updateCarousel() {
        const movie = movies[currentIndex];
        
        $slide.css("background-image", movie.image);
        $link.attr("href", movie.link);
        $text.text(movie.text);
    }

    updateCarousel();

    // Navigare
    function nextSlide() {
        currentIndex = (currentIndex + 1) % movies.length;
        updateCarousel();
    }

    function prevSlide() {
        currentIndex = (currentIndex - 1 + movies.length) % movies.length;
        updateCarousel();
    }

    // Navigare manuala
    $nextBtn.on("click", function() {
        nextSlide();
        resetTimer();
    });

    $prevBtn.on("click", function() {
        prevSlide();
        resetTimer();
    });

    let autoScroll = setInterval(nextSlide, 3000);

    function resetTimer() {
        clearInterval(autoScroll);
        autoScroll = setInterval(nextSlide, 3000);
    }

    // Movie Quiz
    const triviaData = [
        {
            question: "In which 1991 movie does Hannibal Lecter say, 'I'm having a friend for dinner'?",
            options: ["Se7en", "The Silence of the Lambs", "The Shining", "Psycho"],
            correct: 1
        },
        {
            question: "Which movie features the iconic 'Red Pill or Blue Pill' choice?",
            options: ["Inception", "The Matrix", "Star Wars", "Blade Runner"],
            correct: 1
        },
        {
            question: "Who directed the 2010 mind-bending thriller 'Inception'?",
            options: ["Steven Spielberg", "David Fincher", "Christopher Nolan", "Martin Scorsese"],
            correct: 2
        },
        {
            question: "In 'The Dark Knight', which character says 'Why so serious?'",
            options: ["Batman", "The Joker", "Two-Face", "Commissioner Gordon"],
            correct: 1
        },
        {
            question: "Which movie is often called the greatest prison break story ever told?",
            options: ["The Green Mile", "Escape from Alcatraz", "The Shawshank Redemption", "Papillon"],
            correct: 2
        }
    ];

    let triviaIndex = 0;
    let triviaScore = 0;
    let triviaHighScore = localStorage.getItem("movieTriviaHighScore") || 0;

    const $qText = $("#trivia-question");
    const $oContainer = $("#options-container");
    const $feedback = $("#trivia-feedback");
    const $scoreDisp = $("#current-score");
    const $highScoreDisp = $("#high-score");
    const $startBtn = $("#start-trivia-btn");
    const $triviaNextBtn = $("#next-question-btn");

    $highScoreDisp.text(triviaHighScore);

    function startTrivia() {
        triviaScore = 0;
        triviaIndex = 0;
        $scoreDisp.text(triviaScore);
        
        $startBtn.addClass("hidden");
        $feedback.addClass("hidden");
        loadQuestion();
    }

    function loadQuestion() {
        const currentQ = triviaData[triviaIndex];
        $qText.text(currentQ.question);
        
        $oContainer.empty(); 
        $feedback.addClass("hidden");
        $triviaNextBtn.addClass("hidden");

        $.each(currentQ.options, function(index, option) {
            const $btn = $("<button>")
                .text(option)
                .addClass("option-btn")
                .on("click", function() { checkAnswer(index); });
            
            $oContainer.append($btn);
        });
    }

    function checkAnswer(selectedIndex) {
        const correctIndex = triviaData[triviaIndex].correct;
        
        $(".option-btn").prop("disabled", true);

        if (selectedIndex === correctIndex) {
            triviaScore++;
            $scoreDisp.text(triviaScore);
            showFeedback("Correct!", "correct-flash");
        } else {
            showFeedback("Wrong!", "wrong-flash");
        }

        if (triviaIndex < triviaData.length - 1) {
            $triviaNextBtn.removeClass("hidden");
        } else {
            finishGame();
        }
    }

    function showFeedback(message, className) {
        $feedback.text(message)
                 .removeClass("correct-flash wrong-flash")
                 .addClass(className)
                 .removeClass("hidden");
    }

    function finishGame() {
        $qText.text(`Game Over! Final score: ${triviaScore}/${triviaData.length}`);
        $oContainer.empty();
        $startBtn.text("Play Again").removeClass("hidden");

        if (triviaScore > triviaHighScore) {
            triviaHighScore = triviaScore;
            localStorage.setItem("movieTriviaHighScore", triviaHighScore);
            $highScoreDisp.text(triviaHighScore);
            showFeedback("NEW HIGH SCORE!", "correct-flash");
        }
    }

    $startBtn.on("click", startTrivia);

    $triviaNextBtn.on("click", function() {
        triviaIndex++;
        loadQuestion();
    });

});