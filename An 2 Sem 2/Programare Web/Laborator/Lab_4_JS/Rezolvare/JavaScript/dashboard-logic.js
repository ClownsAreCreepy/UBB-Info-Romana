document.addEventListener("DOMContentLoaded", function() {

    // 1. CAROUSEL DATA (Array of Objects as requested by rubric)
    const movies = [
        {
            link: "https://www.imdb.com/title/tt0468569/",
            text: "The Dark Knight",
            // Free cinematic city image for Batman vibe
            image: "url('https://images.unsplash.com/photo-1509347528160-9a9e33742cdb?auto=format&fit=crop&w=1000&q=80')" 
        },
        {
            link: "https://www.imdb.com/title/tt0111161/",
            text: "The Shawshank Redemption",
            // Free dramatic light image
            image: "url('https://pixel.disco.nowtv.com/pcms/27df1758-e3c8-11ef-ac8d-c3c5d7d64510/LAND_16_9?proposition=NOWOTT&language=en-GB&versionId=adf49c5c-bc20-5062-a1de-803adc6f08da)"
        },
        {
            link: "https://www.imdb.com/title/tt0133093/",
            text: "The Matrix",
            // Free green code/tech vibe
            image: "url('https://images.unsplash.com/photo-1526374965328-7f61d4dc18c5?auto=format&fit=crop&w=1000&q=80')"
        },
        {
            link: "https://www.imdb.com/title/tt0109830/",
            text: "Se7en",
            // Free bench/nature vibe
            image: "url('https://images4.alphacoders.com/110/thumb-1920-1101480.jpg')"
        }
    ];

    let currentIndex = 0; // Starts at the first movie

    // Grab the HTML elements
    const slide = document.getElementById("carouselSlide");
    const link = document.getElementById("carouselLink");
    const text = document.getElementById("carouselText");
    const prevBtn = document.getElementById("prevBtn");
    const nextBtn = document.getElementById("nextBtn");

    // 2. FUNCTION TO UPDATE THE SLIDE
    function updateCarousel() {
        slide.style.backgroundImage = movies[currentIndex].image;
        link.href = movies[currentIndex].link;
        text.textContent = movies[currentIndex].text;
    }

    // Load the first movie immediately
    updateCarousel();

    // 3. NAVIGATION LOGIC (Forward)
    function nextSlide() {
        currentIndex++;
        if (currentIndex >= movies.length) {
            currentIndex = 0; // If at the end, loop back to the first slide!
        }
        updateCarousel();
    }

    // NAVIGATION LOGIC (Backward)
    function prevSlide() {
        currentIndex--;
        if (currentIndex < 0) {
            currentIndex = movies.length - 1; // If at the start, loop to the last slide!
        }
        updateCarousel();
    }

    // 4. MANUAL NAVIGATION (Buttons)
    nextBtn.addEventListener("click", function() {
        nextSlide();
        resetTimer(); // Reset the auto-timer so it doesn't double skip
    });

    prevBtn.addEventListener("click", function() {
        prevSlide();
        resetTimer();
    });

    // 5. AUTOMATIC SCROLLING (Every 3 seconds)
    let autoScroll = setInterval(nextSlide, 3000);

    // Helper function to reset the timer if the user clicks a button manually
    function resetTimer() {
        clearInterval(autoScroll);
        autoScroll = setInterval(nextSlide, 3000);
    }
    
    // ==========================================
    // STEP 6: ORIGINAL FUNCTIONALITY (Movie Trivia)
    // ==========================================

    // 1. DATA: Array of objects for the questions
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

    // 2. STATE VARIABLES
    let currentQuestionIndex = 0;
    let score = 0;
    // Get high score from LocalStorage (persistence!) or default to 0
    let highScore = localStorage.getItem("movieTriviaHighScore") || 0;

    // 3. GRAB ELEMENTS
    const questionText = document.getElementById("trivia-question");
    const optionsContainer = document.getElementById("options-container");
    const feedbackDiv = document.getElementById("trivia-feedback");
    const scoreDisplay = document.getElementById("current-score");
    const highScoreDisplay = document.getElementById("high-score");
    const startBtn = document.getElementById("start-trivia-btn");
    const nextQuizzBtn = document.getElementById("next-question-btn");

    // Initialize High Score display
    highScoreDisplay.textContent = highScore;

    // 4. GAME FUNCTIONS
    function startTrivia() {
        score = 0;
        currentQuestionIndex = 0;
        scoreDisplay.textContent = score;
        startBtn.classList.add("hidden");
        feedbackDiv.classList.add("hidden");
        loadQuestion();
    }

    function loadQuestion() {
        const currentQuestion = triviaData[currentQuestionIndex];
        questionText.textContent = currentQuestion.question;
        optionsContainer.innerHTML = ""; // Clear old buttons
        feedbackDiv.classList.add("hidden");
        nextQuizzBtn.classList.add("hidden");

        // Dynamically create a button for each option
        currentQuestion.options.forEach((option, index) => {
            const btn = document.createElement("button");
            btn.textContent = option;
            btn.classList.add("option-btn");
            btn.addEventListener("click", () => checkAnswer(index));
            optionsContainer.appendChild(btn);
        });
    }

    function checkAnswer(selectedIndex) {
        const correctIndex = triviaData[currentQuestionIndex].correct;
        const allButtons = optionsContainer.querySelectorAll(".option-btn");

        // Disable all buttons so they can't change their answer
        allButtons.forEach(btn => btn.disabled = true);

        if (selectedIndex === correctIndex) {
            score++;
            scoreDisplay.textContent = score;
            showFeedback("Correct!", "correct-flash");
        } else {
            showFeedback("Wrong!", "wrong-flash");
        }

        // Show Next button or End Game
        if (currentQuestionIndex < triviaData.length - 1) {
            nextQuizzBtn.classList.remove("hidden");
        } else {
            finishGame();
        }
    }

    function showFeedback(message, className) {
        feedbackDiv.textContent = message;
        feedbackDiv.className = "trivia-feedback " + className;
        feedbackDiv.classList.remove("hidden");
    }

    function finishGame() {
        questionText.textContent = `Game Over! Your final score is ${score}/${triviaData.length}.`;
        optionsContainer.innerHTML = "";
        startBtn.textContent = "Play Again";
        startBtn.classList.remove("hidden");

        // Update High Score if needed
        if (score > highScore) {
            highScore = score;
            localStorage.setItem("movieTriviaHighScore", highScore);
            highScoreDisplay.textContent = highScore;
            showFeedback("NEW HIGH SCORE!", "correct-flash");
        }
    }

    // 5. EVENT LISTENERS
    startBtn.addEventListener("click", startTrivia);
    
    nextQuizzBtn.addEventListener("click", () => {
        currentQuestionIndex++;
        loadQuestion();
    });

});