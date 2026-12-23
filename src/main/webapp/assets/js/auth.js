// Login and register pages: show/hide password, and check that both passwords match.
document.addEventListener("click", function (event) {
    const button = event.target.closest(".field__toggle");
    if (!button) return;
    const input = document.getElementById(button.getAttribute("aria-controls"));
    const show = input.type === "password";
    input.type = show ? "text" : "password";
    button.textContent = show ? "Hide" : "Show";
    button.setAttribute("aria-label", show ? "Hide password" : "Show password");
});

document.addEventListener("input", function () {
    const password = document.getElementById("password");
    const confirmPassword = document.getElementById("confirmPassword");
    if (!confirmPassword) return;
    const same = password.value === confirmPassword.value;
    confirmPassword.setCustomValidity(same ? "" : "Passwords do not match");
});
