$(function() {

    function validateInput($el, hasError) {
        $el.toggleClass("error-border", hasError);
        return !hasError;
    }

    const $socialForm = $("#socialForm");
    const $favPlatform = $("#favPlatform");
    const $hoursSpent = $("#hoursSpent");
    const $contentPref = $("#contentPref");

    // twitter = min 10 hours
    function updateHoursDependency() {
        const isTwitter = $favPlatform.val() === "twitter";
        
        $hoursSpent.prop("min", isTwitter ? 10 : 0);
        
        const currentHours = parseInt($hoursSpent.val());
        if (isTwitter && !isNaN(currentHours) && currentHours < 10) {
            $hoursSpent.val(10); 
        }
    }

    $favPlatform.on("change", updateHoursDependency);


    // validation
    $socialForm.on("submit", function(event) {
        let isFormValid = true;

        if (!validateInput($favPlatform, $favPlatform.val() === "")) isFormValid = false;
        if (!validateInput($contentPref, $.trim($contentPref.val()) === "")) isFormValid = false;

        const minRequiredHours = ($favPlatform.val() === "twitter") ? 10 : 0;
        const hoursValue = parseInt($hoursSpent.val());
        
        const isHoursWrong = isNaN(hoursValue) || hoursValue < minRequiredHours || hoursValue > 24;
        
        if (!validateInput($hoursSpent, isHoursWrong)) isFormValid = false;

        if (!isFormValid) {
            event.preventDefault(); 
            
            if ($favPlatform.val() === "twitter" && hoursValue < 10) {
                alert("If Twitter is your favorite, yo ass ain't spending less than 10 hours daily. Please correct your hours!");
            } else {
                alert("Please fill in all the data necessary correctly for submission!");
            }
        } else {
            event.preventDefault();
            alert("Survey submitted successfully! Thank you.");
        }
    });

});