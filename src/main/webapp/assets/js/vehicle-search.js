(function () {
    "use strict";

    const input = document.getElementById("vehicleSearch");
    const list = document.getElementById("vehicleSuggestions");
    if (!input || !list) return;

    const names = Array.from(list.options)
        .map(option => option.value.trim())
        .filter((name, index, all) => name && all.indexOf(name) === index);

    if (!names.length) {
        input.placeholder = "Nhập hãng hoặc mẫu xe...";
        return;
    }

    const reduceMotion = window.matchMedia("(prefers-reduced-motion: reduce)").matches;
    if (reduceMotion) {
        input.placeholder = "Ví dụ: " + names[0];
        return;
    }

    let nameIndex = 0;
    let letterIndex = 0;
    let deleting = false;

    function animatePlaceholder() {
        const active = document.activeElement === input || input.value.length > 0;
        const name = names[nameIndex];

        if (!active) {
            letterIndex += deleting ? -1 : 1;
            input.placeholder = "Tìm xe: " + name.slice(0, Math.max(0, letterIndex));

            if (!deleting && letterIndex >= name.length) {
                deleting = true;
                window.setTimeout(animatePlaceholder, 1300);
                return;
            }

            if (deleting && letterIndex <= 0) {
                deleting = false;
                nameIndex = (nameIndex + 1) % names.length;
            }
        }

        window.setTimeout(animatePlaceholder, deleting ? 38 : 82);
    }

    input.addEventListener("focus", () => {
        if (!input.value) input.placeholder = "Gõ tên xe để xem gợi ý...";
    });
    input.addEventListener("blur", () => {
        if (!input.value) {
            letterIndex = 0;
            deleting = false;
        }
    });

    animatePlaceholder();
}());
