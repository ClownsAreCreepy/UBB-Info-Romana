$(function() {

    // Men can't click romance
    const $genderSelect = $("#genderSelect");
    const $romanticOption = $("#romanticOption");

    function updateRomanceOption() {
        const isMale = $genderSelect.val() === "barbat";
        
        // For state attributes we use .prop not .attr
        $romanticOption.prop("disabled", isMale);
        
        if (isMale) {
            $romanticOption.prop("selected", false);
        }
    }

    // Show event using.on()
    $genderSelect.on("change", updateRomanceOption);
    updateRomanceOption();


    // Applies red to border
    function validateInput($el, hasError) {
        // .toggleClass' second parameter adds or pulls out the class depending on the condition 
        $el.toggleClass("error-border", hasError);
        return !hasError;
    }


    // Log in validation
    $("#loginForm").on("submit", function(event) {
        let isFormValid = true;

        // Use .trim for safety
        const $email = $("#loginEmail");
        const $pass = $("#loginPassword");

        if (!validateInput($email, $.trim($email.val()) === "")) isFormValid = false;
        if (!validateInput($pass, $.trim($pass.val()) === "")) isFormValid = false;

        if (!isFormValid) {
            event.preventDefault();
            alert("Please fill in both the E-mail and the password");
        }
    });


    // Sign in validation 
    $("#signupForm").on("submit", function(event) {
        let isFormValid = true;

        // Validate fields with a single set of rules
        const fields = ["#lastName", "#username", "#email", "#password", "#feedback"];
        
        fields.forEach(selector => {
            const $field = $(selector);
            if (!validateInput($field, $.trim($field.val()) === "")) {
                isFormValid = false;
            }
        });

        // Validate age
        const $age = $("#ageInput");
        const ageValue = parseInt($age.val());
        const isAgeWrong = isNaN(ageValue) || ageValue < 9 || ageValue > 90;
        
        if (!validateInput($age, isAgeWrong)) {
            isFormValid = false;
        }

        if (!isFormValid) {
            event.preventDefault();
            alert("Please correct all errors!");
        }
    });
});