window.onload = () => {
    const photoInput = document.getElementById('photo');
    const photoPreview = document.getElementById('photoPreview');

    if (photoInput && photoPreview) {
        photoInput.addEventListener('change', (e) => {
            const file = e.target.files[0];
            if (file) {
                const reader = new FileReader();
                reader.onload = (event) => {
                    photoPreview.src = event.target.result;
                };
                reader.readAsDataURL(file);
            }
        });
    }

    const ingredientsContainer = document.getElementById('ingredientsContainer');
    const addIngredientBtn = document.getElementById('addIngredientBtn');
    const ingredientTemplate = document.getElementById('ingredientRowTemplate');

    addIngredientBtn.addEventListener('click', () => {
        const clone = ingredientTemplate.content.cloneNode(true);
        ingredientsContainer.appendChild(clone);
    });

    const stepsContainer = document.getElementById('stepsContainer');
    const addStepBtn = document.getElementById('addStepBtn');
    const stepTemplate = document.getElementById('stepRowTemplate');

    addStepBtn.addEventListener('click', () => {
        const clone = stepTemplate.content.cloneNode(true);
        stepsContainer.appendChild(clone);
        updateStepNumbers()
    });
};

function removeProductRow(button) {
    const container = document.getElementById('ingredientsContainer');
    if (container.children.length > 1) {
        button.closest('.ingredient-row').remove();
    } else {
        const row = button.closest('.ingredient-row');
        row.querySelectorAll('select').forEach(select => select.value = '');
        row.querySelector('input').value = '1';
    }
}

function removeStepRow(button) {
    const container = document.getElementById('stepsContainer');
    if (container.children.length > 1) {
        button.closest('.step-row').remove();
        updateStepNumbers();
    } else {
        button.closest('.step-row').querySelector('textarea').value = '';
    }
}

function updateStepNumbers() {
    const numbers = document.querySelectorAll('.step-badge');
    numbers.forEach((span, index) => {
        span.textContent = index + 1 + "";
    });
}