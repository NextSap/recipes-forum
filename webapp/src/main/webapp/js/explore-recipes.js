document.addEventListener("DOMContentLoaded", () => {
    const modeInput = document.getElementById("searchModeInput");
    const advancedPanel = document.getElementById("advancedFields");
    const modeButtons = document.querySelectorAll(".mode-switch__btn");

    modeButtons.forEach((btn) => {
        btn.addEventListener("click", () => {
            const selectedMode = btn.dataset.mode;
            if (!modeInput || !advancedPanel) {
                return;
            }

            modeInput.value = selectedMode;
            advancedPanel.hidden = selectedMode !== "advanced";

            modeButtons.forEach((b) => {
                b.classList.toggle("is-active", b.dataset.mode === selectedMode);
            });
        });
    });

    document.querySelectorAll(".tag-pill input[type='checkbox']").forEach((checkbox) => {
        checkbox.addEventListener("change", () => {
            checkbox.closest(".tag-pill")?.classList.toggle("is-checked", checkbox.checked);
        });
    });
});