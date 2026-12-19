$(function() {

    let hasChanges = false;
    let currentSelectedId = "";

    const $userSelect = $("#userSelect");
    const $editUsername = $("#editUsername");
    const $editRole = $("#editRole");
    const $btnSaveUser = $("#btnSaveUser");
    const $editCsrfToken = $("#editCsrfToken");

    function loadUserData(userId) {
        if (!userId) {
            clearForm();
            return;
        }

        $.ajax({
            url: `../get_user.php`,
            type: 'GET',
            data: { id: userId },
            dataType: 'json',
            success: function(user) {
                if (user.error) {
                    alert("Eroare Server: " + user.error);
                    return;
                }

                $editUsername.val(user.username).prop("disabled", false);
                $editRole.val(user.role).prop("disabled", false);

                hasChanges = false;
                $btnSaveUser.prop("disabled", true);
                currentSelectedId = userId;
            },
            error: function(xhr, status, error) {
                alert("Error! Details: " + error);
            }
        });
    }


    function saveUserData(userId, username, role, callback) {
        
        $.ajax({
            url: "../save_user.php",
            type: "POST",
            dataType: "json",
            data: {
                id: userId,
                username: username,
                role: role,
                csrf_token: $editCsrfToken.val() 
            },
            success: function(result) {
                if (result.error) {
                    alert("Failed save: " + result.error);
                    return;
                }

                alert(result.message);
                
                const $row = $(`#user-row-${userId}`);
                if ($row.length) {
                    $row.find(".col-username").text(username);
                    $row.find(".col-role").html(`<b>${role}</b>`);
                }

                const $option = $userSelect.find(`option[value='${userId}']`);
                if ($option.length) {
                    $option.text(`ID: ${userId} (${username})`);
                }
                
                hasChanges = false;
                $btnSaveUser.prop("disabled", true);

                if (callback) callback();
            },
            error: function(xhr, status, error) {
                alert("Error! Details: " + error);
            }
        });
    }

    function markAsDirty() {
        if (!hasChanges) {
            hasChanges = true;
            $btnSaveUser.prop("disabled", false);
        }
    }

    $editUsername.on("input", markAsDirty);
    $editRole.on("change", markAsDirty);

    $userSelect.on("change", function() {
        const nextId = $(this).val();

        if (!hasChanges) {
            loadUserData(nextId);
            return;
        }

        const userWantsToSave = confirm("You have unsaved changes! Do you wish to save them first?");

        if (userWantsToSave) {
            saveUserData(currentSelectedId, $editUsername.val(), $editRole.val(), function() {
                loadUserData(nextId);
            });
        } else {
            hasChanges = false;
            loadUserData(nextId);
        }
    });

    $btnSaveUser.on("click", function() {
        saveUserData(currentSelectedId, $editUsername.val(), $editRole.val(), function() {
            loadUserData(currentSelectedId);
        });
    });

    function clearForm() {
        $editUsername.val("").prop("disabled", true);
        $editRole.val("user").prop("disabled", true);
        $btnSaveUser.prop("disabled", true);
        hasChanges = false;
        currentSelectedId = "";
    }
});