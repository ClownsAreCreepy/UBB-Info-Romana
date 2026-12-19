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

        const $user = $("input[name='username']"); // Select by name to be safe
        const $pass = $("input[name='password']");
        const $captcha = $("#captchaCode");        // BotDetect input

        // Validate Username
        if (!validateInput($user, $.trim($user.val()) === "")) isFormValid = false;
        
        // Validate Password
        if (!validateInput($pass, $.trim($pass.val()) === "")) isFormValid = false;
        
        // Validate Captcha (New!)
        if (!validateInput($captcha, $.trim($captcha.val()) === "")) isFormValid = false;

        if (!isFormValid) {
            event.preventDefault();
            alert("Please fill in all fields");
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