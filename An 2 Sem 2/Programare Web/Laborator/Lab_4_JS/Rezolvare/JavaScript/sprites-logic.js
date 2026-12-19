document.addEventListener("DOMContentLoaded", function() {

    // Helper function to apply/remove the red border
    function validateInput(inputElement, hasError) {
        if (hasError) {
            inputElement.classList.add("error-border");
            return false;
        } else {
            inputElement.classList.remove("error-border");
            return true;
        }
    }

    // Grab the form and all its inputs
    const socialForm = document.getElementById("socialForm");
    const favPlatform = document.getElementById("favPlatform");
    const hoursSpent = document.getElementById("hoursSpent");
    const contentPref = document.getElementById("contentPref");

    // ==========================================
    // STEP 2: DEPENDENȚE (Twitter = min 10 hours)
    // ==========================================
    function updateHoursDependency() {
        if (favPlatform.value === "twitter") {
            // If Twitter is selected, force the minimum to be 10
            hoursSpent.min = 10;
            
            // If they already typed a number less than 10, automatically bump it to 10!
            if (hoursSpent.value !== "" && parseInt(hoursSpent.value) < 10) {
                hoursSpent.value = 10; 
            }
        } else {
            // Otherwise, back to normal (0)
            hoursSpent.min = 0;
        }
    }

    // Listen for the user changing the dropdown
    favPlatform.addEventListener("change", updateHoursDependency);


    // ==========================================
    // FORM SUBMIT VALIDATION
    // ==========================================
    socialForm.addEventListener("submit", function(event) {
        let isFormValid = true;

        // Check if text/select fields are empty
        if (!validateInput(favPlatform, favPlatform.value === "")) isFormValid = false;
        if (!validateInput(contentPref, contentPref.value.trim() === "")) isFormValid = false;

        // Determine our dynamic minimum
        let minRequiredHours = 0;
        if (favPlatform.value === "twitter") {
            minRequiredHours = 10;
        }

        // Check the hours (Must be between minRequiredHours and 24)
        const hoursValue = parseInt(hoursSpent.value);
        const isHoursWrong = isNaN(hoursValue) || hoursValue < minRequiredHours || hoursValue > 24;
        
        if (!validateInput(hoursSpent, isHoursWrong)) isFormValid = false;

        // If any errors exist, stop the form and alert the user
        if (isFormValid === false) {
            event.preventDefault(); // Stops the page from refreshing
            
            // A custom callout if they lie about their Twitter hours!
            if (favPlatform.value === "twitter" && hoursValue < 10) {
                alert("If Twitter is your favorite, yo ass ain't spending less than 10 hours daily. Please correct your hours!");
            } else {
                alert("Please fill in all the data necessary correctly for submission!");
            }
            
        } else {
            // Success!
            event.preventDefault(); // Prevents page reload just for this demo
            alert("Survey submitted successfully! Thank you.");
        }
    });

});