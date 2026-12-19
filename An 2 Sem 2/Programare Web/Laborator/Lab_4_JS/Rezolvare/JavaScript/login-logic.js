document.addEventListener("DOMContentLoaded", function() {

    // ==========================================
    // PART 1: DEPENDENȚE (Men can't click Romance)
    // ==========================================
    const genderSelect = document.getElementById("genderSelect");
    const romanticOption = document.getElementById("romanticOption");

    function updateRomanceOption() {
        if (genderSelect.value === "barbat") {
            romanticOption.disabled = true;
            romanticOption.selected = false;
        } else {
            romanticOption.disabled = false;
        }
    }
    
    // Listen for changes, and run once on page load
    genderSelect.addEventListener("change", updateRomanceOption);
    updateRomanceOption();


    // ==========================================
    // HELPER FUNCTION: APPLIES THE RED BORDER
    // ==========================================
    // This function takes an input and a "condition". If the condition is true (it has an error), it turns red.
    function validateInput(inputElement, hasError) {
        if (hasError) {
            inputElement.classList.add("error-border");
            return false; // False means validation failed
        } else {
            inputElement.classList.remove("error-border");
            return true;  // True means it's good!
        }
    }


    // ==========================================
    // PART 2: LOGIN FORM VALIDATION (Top Form)
    // ==========================================
    const loginForm = document.getElementById("loginForm");
    const loginEmail = document.getElementById("loginEmail");
    const loginPassword = document.getElementById("loginPassword");

    loginForm.addEventListener("submit", function(event) {
        let isFormValid = true;

        // Check if email or password are empty (.trim() removes accidental spaces)
        if (!validateInput(loginEmail, loginEmail.value.trim() === "")) isFormValid = false;
        if (!validateInput(loginPassword, loginPassword.value.trim() === "")) isFormValid = false;

        // If anything is empty, STOP the form from submitting
        if (isFormValid === false) {
            event.preventDefault(); 
            alert("Please fill in both the E-mail and the password");
        }
    });


    // ==========================================
    // PART 3: SIGN UP FORM VALIDATION (Bottom Form)
    // ==========================================
    const signupForm = document.getElementById("signupForm");
    
    // Grab all the inputs we want to check
    const lastName = document.getElementById("lastName");
    const ageInput = document.getElementById("ageInput");
    const username = document.getElementById("username");
    const email = document.getElementById("email");
    const password = document.getElementById("password");
    const feedback = document.getElementById("feedback");

    signupForm.addEventListener("submit", function(event) {
        let isFormValid = true;

        // 1. Check for empty text fields
        if (!validateInput(lastName, lastName.value.trim() === "")) isFormValid = false;
        if (!validateInput(username, username.value.trim() === "")) isFormValid = false;
        if (!validateInput(email, email.value.trim() === "")) isFormValid = false;
        if (!validateInput(password, password.value.trim() === "")) isFormValid = false;
        if (!validateInput(feedback, feedback.value.trim() === "")) isFormValid = false;

        // 2. Check the Age specifically (must not be empty, must be >= 9 and <= 90)
        // We use parseInt to turn the text they typed into an actual math number
        const ageValue = parseInt(ageInput.value);
        const isAgeWrong = isNaN(ageValue) || ageValue < 9 || ageValue > 90;
        
        // If any error was found, STOP the form
        if (isFormValid === false) {
            event.preventDefault(); 
            alert("Please correct all errors!");
        }
    });

});