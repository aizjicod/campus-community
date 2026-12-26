// Like, Save and Follow buttons on the home page and on profile pages.
(function () {
    "use strict";

    const ctx = document.currentScript.dataset.ctx;
    const csrfToken = document.currentScript.dataset.csrf;

    function show(button, on) {
        button.setAttribute("aria-pressed", on);
        if (button.matches(".like")) {
            const count = button.querySelector("span");
            count.textContent = Number(count.textContent) + (on ? 1 : -1);
        } else if (button.matches(".save")) {
            button.querySelector("span").textContent = on ? "Saved" : "Save";
        } else {
            button.textContent = on ? "Following" : "Follow";
        }
    }

    function send(button, on) {
        if (button.matches(".follow")) {
            return post("/profile/follow", {
                followingId: button.dataset.userId, action: on ? "follow" : "unfollow", csrfToken: csrfToken
            });
        }
        const url = button.matches(".like")
            ? (on ? "/posts/like" : "/posts/unlike")
            : (on ? "/posts/favorite" : "/posts/favorite/remove");
        return post(url, { postId: button.dataset.postId });
    }

    async function post(url, values) {
        const response = await fetch(ctx + url, { method: "POST", body: new URLSearchParams(values) });
        // When the session has ended, the server sends us to the login page.
        if (!response.ok || response.url.endsWith("/auth/login")) {
            throw new Error("Not saved: HTTP " + response.status);
        }
    }

    document.addEventListener("click", async function (event) {
        const button = event.target.closest(".like, .save, .follow");
        if (!button || button.type !== "button" || button.disabled) return;
        const on = button.getAttribute("aria-pressed") !== "true";
        button.disabled = true;
        show(button, on);
        try {
            await send(button, on);
        } catch (error) {
            show(button, !on); // It was not saved, so change it back.
            alert("That did not work. Please refresh the page and try again.");
        }
        button.disabled = false;
    });
})();
