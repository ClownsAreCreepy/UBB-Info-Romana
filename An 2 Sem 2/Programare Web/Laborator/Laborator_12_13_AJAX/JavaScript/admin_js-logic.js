document.addEventListener("DOMContentLoaded", function() {

    let hasChanges = false;
    let currentSelectedId = "";

    const userSelect = document.getElementById("userSelect");
    const editUsername = document.getElementById("editUsername");
    const editRole = document.getElementById("editRole");
    const btnSaveUser = document.getElementById("btnSaveUser");
    const editCsrfToken = document.getElementById("editCsrfToken");

    function loadUserData(userId) {
        if (!userId) {
            clearForm();
            return;
        }

        fetch(`../get_user.php?id=${userId}`)
            .then(response => {
                if (!response.ok) throw new Error("Server communication offline.");
                return response.json();
            })
            .then(user => {
                if (user.error) {
                    alert("Eroare Server: " + user.error);
                    return;
                }

                // Populate fields
                editUsername.value = user.username;
                editRole.value = user.role;

                // Unlock inputs for editing
                editUsername.disabled = false;
                editRole.disabled = false;

                // Reset tracking state
                hasChanges = false;
                btnSaveUser.disabled = true;
                currentSelectedId = userId;
            })
            .catch(error => {
                alert("Error! Details: " + error.message);
            });
    }

    function saveUserData(userId, username, role, callback) {
        const tokenValue = editCsrfToken.value;
        const payload = `id=${userId}&username=${encodeURIComponent(username)}&role=${encodeURIComponent(role)}&csrf_token=${tokenValue}`;

        fetch("../save_user.php", {
            method: "POST",
            headers: {
                "Content-Type": "application/x-www-form-urlencoded"
            },
            body: payload
        })
        .then(response => {
            if (!response.ok) throw new Error("Network latency or server breakdown.");
            return response.json();
        })
        .then(result => {
            if (result.error) {
                alert("Failed save: " + result.error);
                return;
            }

            alert(result.message);
            
            const rowToUpdate = document.getElementById(`user-row-${userId}`);
            if (rowToUpdate) {
                rowToUpdate.querySelector(".col-username").textContent = username;
                rowToUpdate.querySelector(".col-role").innerHTML = `<b>${role}</b>`;
            }

            const optionToUpdate = document.querySelector(`#userSelect option[value='${userId}']`);
            if (optionToUpdate) {
                optionToUpdate.textContent = `ID: ${userId} (${username})`;
            }
            
            hasChanges = false;
            btnSaveUser.disabled = true;

            if (callback) callback();
        })
        .catch(error => {
            alert("Error! Details: " + error.message);
        });
    }

    function markAsDirty() {
        if (!hasChanges) {
            hasChanges = true;
            btnSaveUser.disabled = false;
        }
    }

    // Attach listeners to detect keystrokes or role selection changes
    editUsername.addEventListener("input", markAsDirty);
    editRole.addEventListener("change", markAsDirty);


    userSelect.addEventListener("change", function(event) {
        const nextId = userSelect.value;

        if (!hasChanges) {
            loadUserData(nextId);
            return;
        }

        //Trigger the confirmation modal loop
        const userWantsToSave = confirm("You have unsaved changes! Do you wish to save them first?");

        if (userWantsToSave) {
            saveUserData(currentSelectedId, editUsername.value, editRole.value, function() {
                loadUserData(nextId);
            });
        } else {
            hasChanges = false;
            loadUserData(nextId);
        }
    });

    btnSaveUser.addEventListener("click", function() {
        saveUserData(currentSelectedId, editUsername.value, editRole.value, function() {
            loadUserData(currentSelectedId);
        });
    });

    // Helper to revert elements if no user selected
    function clearForm() {
        editUsername.value = "";
        editRole.value = "user";
        editUsername.disabled = true;
        editRole.disabled = true;
        btnSaveUser.disabled = true;
        hasChanges = false;
        currentSelectedId = "";
    }
});