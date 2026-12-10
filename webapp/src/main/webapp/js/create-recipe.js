window.onload = () => {
    if (document.getElementById('productsContainer').children.length === 0)
        addProductRow();
    if (document.getElementById('stepsContainer').children.length === 0)
        addStepRow();
    recipeFormValidation();
}

function addProductRow() {
    const container = document.getElementById('productsContainer');
    const productTemplate = document.getElementById('productSelectTemplate');
    const unitTemplate = document.getElementById('unitSelectTemplate');

    const row = document.createElement('div');
    row.className = 'product-row';

    const productSelectClone = productTemplate.content.cloneNode(true);
    const unitSelectClone = unitTemplate.content.cloneNode(true);

    const qtyInput = document.createElement('input');
    qtyInput.type = 'number';
    qtyInput.name = 'quantities[]';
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

    row.appendChild(productSelectClone);
    row.appendChild(qtyInput);
    row.appendChild(unitSelectClone);
    row.appendChild(removeBtn);

    container.appendChild(row);
}

function removeProductRow(button) {
    const container = document.getElementById('productsContainer');
    if (container.children.length > 1) {
        button.closest('.product-row').remove();
    } else {
        const row = button.closest('.product-row');
        row.querySelectorAll('select').forEach(select => select.value = '');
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

    // Tags
    const checkedTags = document.querySelectorAll('input[name="tags"]:checked');
    if (checkedTags.length === 0)
        errorMessages.push("Au moins un tag est requis");

    // Products, Quantities & Units
    const productRows = document.querySelectorAll('#productsContainer .product-row');
    if (productRows.length === 0)
        errorMessages.push("Au moins un produit est requis");

    for (let i = 0; i < productRows.length; i++) {
        const row = productRows[i];
        const productSelect = row.querySelector('select[name="productIds[]"]');
        const qtyInput = row.querySelector('.quantity-input');
        const unitSelect = row.querySelector('select[name="unitIds[]"]');

        if (!productSelect || productSelect.value === "")
            errorMessages.push(`Veuillez sélectionner un ingrédient à la ligne ${i + 1}`);

        const productQuantity = parseFloat(qtyInput.value);
        if (isNaN(productQuantity) || productQuantity <= 0)
            errorMessages.push(`La quantité du produit ${i + 1} doit être supérieure à 0`);

        if (!unitSelect || unitSelect.value === "")
            errorMessages.push(`Veuillez sélectionner une unité de mesure à la ligne ${i + 1}`);
    }

    // Steps
    const steps = document.getElementsByClassName("step-textarea");
    if (steps.length === 0)
        errorMessages.push("Au moins une étape est requise");
    for (let i = 0; i < steps.length; i++) {
        const stepInstruction = steps[i].value.trim();
        if (stepInstruction.length === 0)
            errorMessages.push(`La description de l'étape ${i + 1} est requise`);
        if (stepInstruction.length > 4000)
            errorMessages.push(`La description de l'étape ${i + 1} doit être inférieure à 4000 caractères`);
    }

    return {
        isError: errorMessages.length !== 0,
        message: "Erreur:\n" + errorMessages.join("\n")
    }
}

function showErrorMessage(message) {
    const errorBox = document.getElementById("formErrorBox");
    if (errorBox) {
        errorBox.textContent = message;
        errorBox.style.display = message ? 'block' : 'none';
    }
}