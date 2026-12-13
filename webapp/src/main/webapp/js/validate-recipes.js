window.onload =  () => {
    const checkboxes = document.querySelectorAll('.recipe-checkbox:not(:disabled)');
    const selectedCountSpan = document.getElementById('selectedCount');
    const btnPublish = document.getElementById('btnPublishSelected');
    const btnReject = document.getElementById('btnRejectSelected');

    function updateBatchButtons() {
        const checkedCount = document.querySelectorAll('.recipe-checkbox:checked').length;
        selectedCountSpan.textContent = checkedCount;
        btnPublish.disabled = checkedCount === 0;
        btnReject.disabled = checkedCount === 0;
    }

    checkboxes.forEach(cb => cb.addEventListener('change', updateBatchButtons));
    updateBatchButtons();
};