// Home page: Like, Save and Follow buttons.
// TODO (backend): these only change on the screen. Nothing is saved until a request is sent to the server.
// The ids are ready: button.dataset.postId and button.dataset.userId.
document.addEventListener("click", function (event) {
    const button = event.target.closest(".like, .save, .follow");
    if (!button) return;

    const on = button.getAttribute("aria-pressed") !== "true";
    button.setAttribute("aria-pressed", on);

    if (button.matches(".like")) {
        const count = button.querySelector("span");
        count.textContent = Number(count.textContent) + (on ? 1 : -1);
    } else if (button.matches(".save")) {
        button.querySelector("span").textContent = on ? "Saved" : "Save";
    } else {
        button.textContent = on ? "Following" : "Follow";
    }
});
