document.addEventListener("DOMContentLoaded", function () {
    // Enable Bootstrap client-side validation styling
    var forms = document.querySelectorAll(".needs-validation");
    Array.prototype.slice.call(forms).forEach(function (form) {
        form.addEventListener("submit", function (event) {
            if (!form.checkValidity()) {
                event.preventDefault();
                event.stopPropagation();
            }
            form.classList.add("was-validated");
        }, false);
    });

    // Toggle password visibility buttons
    document.querySelectorAll("[data-toggle-password]").forEach(function (btn) {
        btn.addEventListener("click", function () {
            var targetId = btn.getAttribute("data-toggle-password");
            var input = document.getElementById(targetId);
            if (!input) return;
            var isPassword = input.type === "password";
            input.type = isPassword ? "text" : "password";
            var icon = btn.querySelector("i");
            if (icon) {
                icon.className = isPassword ? "bi bi-eye-slash" : "bi bi-eye";
            }
        });
    });

    // Populate Exchange Request Modal dynamically
    var requestModal = document.getElementById("sendRequestModal");
    if (requestModal) {
        requestModal.addEventListener("show.bs.modal", function (event) {
            var button = event.relatedTarget;
            if (!button) return;
            var skillId = button.getAttribute("data-skill-id");
            var skillName = button.getAttribute("data-skill-name");
            var peerName = button.getAttribute("data-peer-name");
            var skillType = button.getAttribute("data-skill-type");

            var idInput = document.getElementById("modalSkillId");
            var titleEl = document.getElementById("modalSkillTitle");
            var subEl = document.getElementById("modalPeerSubtitle");
            var msgEl = document.getElementById("modalRequestMessage");

            if (idInput) idInput.value = skillId || "";
            if (titleEl) titleEl.textContent = skillName || "Skill Exchange";
            if (subEl) {
                var verb = skillType === "TEACH" ? "Offered by" : "Wanted by";
                subEl.textContent = verb + " " + (peerName || "Peer Student");
            }
            if (msgEl) {
                msgEl.value = "Hi " + (peerName || "there") + "! I saw your '" + (skillName || "skill")
                    + "' listing on SkillBridge and would love to connect for a peer learning session.";
            }
        });
    }

    // Client-side password match checks for registration and password update forms
    bindPasswordMatch("regPassword", "regConfirmPassword");
    bindPasswordMatch("newPass", "confPass");
});

function bindPasswordMatch(passId, confirmId) {
    var passEl = document.getElementById(passId);
    var confirmEl = document.getElementById(confirmId);
    if (!passEl || !confirmEl) return;

    function validateMatch() {
        if (confirmEl.value && passEl.value !== confirmEl.value) {
            confirmEl.setCustomValidity("Passwords do not match.");
        } else {
            confirmEl.setCustomValidity("");
        }
    }

    passEl.addEventListener("input", validateMatch);
    confirmEl.addEventListener("input", validateMatch);
}

function fillDemoStudent(email, password) {
    var emailInput = document.getElementById("loginEmail");
    var passInput = document.getElementById("loginPassword");
    if (emailInput) emailInput.value = email;
    if (passInput) passInput.value = password;
}
