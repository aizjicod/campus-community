// Shared JavaScript, loaded on every page by footer.jspf.
(function () {
    "use strict";

    const dbStatus = document.getElementById("db-status");
    if (!dbStatus) {
        return;
    }

    fetch(dbStatus.dataset.url)
        .then((response) => response.json())
        .then((health) => {
            const up = health.database === "UP";
            dbStatus.textContent = up ? "Connected" : "Not connected. See the README setup steps.";
            dbStatus.classList.add(up ? "status--up" : "status--down");
        })
        .catch(() => {
            dbStatus.textContent = "Could not be checked";
            dbStatus.classList.add("status--down");
        });
})();
