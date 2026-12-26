// Create post page: checks the picture before it is sent, and shows a preview.
(function () {
    "use strict";

    const input = document.getElementById("image");
    const preview = document.getElementById("imagePreview");

    input.addEventListener("change", function () {
        const file = input.files[0];
        let problem = "";
        if (file && !["image/jpeg", "image/png", "image/webp"].includes(file.type)) {
            problem = "Please choose a JPG, PNG or WebP picture.";
        } else if (file && file.size > 5 * 1024 * 1024) {
            problem = "This picture is too big. Please choose one up to 5 MB.";
        }
        input.setCustomValidity(problem);
        if (problem) input.reportValidity();

        URL.revokeObjectURL(preview.src);
        preview.hidden = !file || problem !== "";
        if (!preview.hidden) preview.src = URL.createObjectURL(file);
    });
})();
