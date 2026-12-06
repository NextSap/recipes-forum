window.onload = () => {
    addProductRow();
    addStepRow();
    recipeFormValidation();
}

function addProductRow() {
    const container = document.getElementById('productsContainer');
    const template = document.getElementById('productSelectTemplate');

    const row = document.createElement('div');
    row.className = 'product-row';

    const selectClone = template.content.cloneNode(true);

    const qtyInput = document.createElement('input');
    qtyInput.type = 'number';
    qtyInput.name = 'quantites[]';
    qtyInput.classList.add("quantity-input");
    qtyInput.min = '0.001';
    qtyInput.step = 'any';
    qtyInput.value = '1';

    const removeBtn = document.createElement('button');
    removeBtn.type = 'button';
    removeBtn.className = 'btn-remove';
    removeBtn.title = 'Supprimer';
    removeBtn.innerHTML = '&times;';
    removeBtn.onclick = function () {
        removeProductRow(this);
    };

    row.appendChild(selectClone);
    row.appendChild(qtyInput);
    row.appendChild(removeBtn);

    container.appendChild(row);
}

function removeProductRow(button) {
    const container = document.getElementById('productsContainer');
    if (container.children.length > 1) {
        button.closest('.product-row').remove();
    } else {
        const row = button.closest('.product-row');
        row.querySelector('select').value = '';
        row.querySelector('input').value = '1';
    }
}

function addStepRow() {
    const container = document.getElementById('stepsContainer');
    const stepCount = container.children.length + 1;

    const row = document.createElement('div');
    row.className = 'step-row';
    row.innerHTML = `
        <span class="step-number">${stepCount}</span>
        <textarea name="steps[]" class="step-textarea" rows="2"></textarea>
        <button type="button" class="btn-remove" onclick="removeStepRow(this)" title="Supprimer">&times;</button>
    `;

    container.appendChild(row);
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
    const numbers = document.querySelectorAll('#stepsContainer .step-number');
    numbers.forEach((span, index) => {
        span.textContent = index + 1 + "";
    });
}

function toggleQuickAdd(boxId) {
    const box = document.getElementById(boxId);
    box.style.display = (box.style.display === 'none') ? 'flex' : 'none';
}

function recipeFormValidation() {
    const recipeForm = document.getElementById("recipeForm");
    if (recipeForm) {
        recipeForm.onsubmit = (event) => {
            showErrorMessage("");
            const {isError, message} = recipeFormValidateInputs();

            if (isError) {
                event.preventDefault();
                showErrorMessage(message);
            }
        }
    }
}

function recipeFormValidateInputs() {
    let errorMessages = [];

    // Title
    const title = document.getElementById("title").value.trim();
    if (title.length === 0)
        errorMessages.push("Le titre est requis");
    if (title.length > 200)
        errorMessages.push("Le titre doit être inférieur à 200 caractères");

    // Description
    const description = document.getElementById("description").value.trim();
    if (description.length === 0)
        errorMessages.push("La description est requise");
    if (description.length > 4000)
        errorMessages.push("La description doit être inférieure à 4000 caractères");

    // Products
    const productQuantities = document.getElementsByClassName("quantity-input");
    if (productQuantities.length === 0)
        errorMessages.push("Au moins un produit est requis");
    for (let i = 0; i < productQuantities.length; i++) {
        const productQuantity = productQuantities.value;
        if (productQuantity <= 0)
            errorMessages.push(`La quantité du produit ${i + 1} doit être supérieure à 0`);
    }

    // Steps
    const steps = document.getElementsByClassName("step-textarea");
    if (steps.length === 0)
        errorMessages.push("Au moins une étape est requise");
    for (let i = 0; i < steps.length; i++) {
        const stepInstruction = steps[i].value;
        if (stepInstruction.length === 0)
            errorMessages.push(`La description de l'étape ${i + 1} est requise`);
        if (stepInstruction.length > 4000)
            errorMessages.push(`La description de l'étape ${i + 1} doit être inférieure à 4000 caractères`);
    }

    return {
        isError: errorMessages.length !== 0,
        message: "Error: " + errorMessages.join("\n")
    }
}

function showErrorMessage(message) {
    // TODO
}