document.addEventListener("DOMContentLoaded", () => {
    const form = document.getElementById("batchModerationForm");
    if (!form) return;

    const actionInput = document.getElementById("batchActionInput");
    const selectAll = document.getElementById("selectAllRecipes");
    const checkboxes = Array.from(form.querySelectorAll(".recipe-checkbox"));
    const selectedCount = document.getElementById("selectedCount");
    const btnPublish = document.getElementById("btnPublishSelected");
    const btnReject = document.getElementById("btnRejectSelected");

    const rejectPanel = document.getElementById("rejectPanel");
    const rejectReason = document.getElementById("rejectReason");
    const rejectError = document.getElementById("rejectError");
    const btnConfirmReject = document.getElementById("btnConfirmReject");
    const btnCancelReject = document.getElementById("btnCancelReject");

    function updateState() {
        const checked = checkboxes.filter(cb => cb.checked);
        const count = checked.length;

        selectedCount.textContent = count;
        btnPublish.disabled = count === 0;
        btnReject.disabled = count === 0;

        if (selectAll) {
            selectAll.checked = count > 0 && count === checkboxes.length;
            selectAll.indeterminate = count > 0 && count < checkboxes.length;
        }

        checkboxes.forEach(cb => {
            const row = cb.closest(".mod-row");
            if (row) row.classList.toggle("is-selected", cb.checked);
        });

        if (count === 0 && rejectPanel) {
            rejectPanel.hidden = true;
            rejectError.hidden = true;
        }
    }

    if (selectAll) {
        selectAll.addEventListener("change", () => {
            checkboxes.forEach(cb => {
                cb.checked = selectAll.checked;
            });
            updateState();
        });
    }

    checkboxes.forEach(cb => cb.addEventListener("change", updateState));

    btnPublish.addEventListener("click", () => {
        if (btnPublish.disabled) return;
        actionInput.value = "PUBLISH";
        btnPublish.disabled = true;
        btnReject.disabled = true;
        form.submit();
    });

    btnReject.addEventListener("click", () => {
        if (btnReject.disabled) return;
        rejectPanel.hidden = false;
        rejectError.hidden = true;
        rejectReason.focus();
    });

    btnCancelReject.addEventListener("click", () => {
        rejectPanel.hidden = true;
        rejectError.hidden = true;
        rejectReason.value = "";
    });

    btnConfirmReject.addEventListener("click", () => {
        if (!rejectReason.value.trim()) {
            rejectError.hidden = false;
            rejectReason.focus();
            return;
        }
        actionInput.value = "REJECT";
        btnConfirmReject.disabled = true;
        form.submit();
    });

    updateState();
});