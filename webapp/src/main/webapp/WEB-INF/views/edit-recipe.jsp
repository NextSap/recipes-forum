<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.*" %>
<%@ page import="be.lesdalton.models.*" %>

<%
    Recipe recipe = (Recipe) request.getAttribute("recipe");
    List<Tag> allTags = request.getAttribute("tags") != null ? (List<Tag>) request.getAttribute("tags") : List.of();
    List<Product> allProducts = request.getAttribute("products") != null ? (List<Product>) request.getAttribute("products") : List.of();
    List<StockUnit> allUnits = request.getAttribute("stockUnits") != null ? (List<StockUnit>) request.getAttribute("stockUnits") : List.of();

    Set<Integer> selectedTagIds = new HashSet<>();
    if (recipe.getTags() != null) {
        for (Tag t : recipe.getTags()) {
            selectedTagIds.add(t.getId());
        }
    }

    String flashError = (String) request.getAttribute("flashError");
    String contextPath = request.getContextPath();

    String currentPhotoUrl = (recipe.photoBase64() != null && !recipe.photoBase64().isBlank())
            ? "data:image/jpeg;base64," + recipe.photoBase64()
            : "";
%>

<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Modifier la recette — <%= recipe.getName() %></title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600&family=Playfair+Display:wght@700&display=swap" rel="stylesheet">

    <link rel="stylesheet" href="<%= contextPath %>/styles/edit-recipe.css">
    <script src="<%= contextPath %>/js/edit-recipe.js" defer></script>
</head>
<body>

<div class="page-wrapper">
    <!-- Header -->
    <header class="edit-header">
        <div>
            <span class="eyebrow">MES RECETTES</span>
            <h1 class="page-title">Modifier la recette</h1>
        </div>
        <a href="<%= contextPath %>/recipes/mine" class="btn-outline">Retour à mes recettes</a>
    </header>

    <!-- Error message -->
    <% if (flashError != null) { %>
    <div class="alert alert-error"><%= flashError %></div>
    <% } %>

    <form id="editRecipeForm" action="<%= contextPath %>/recipes/edit" method="post" enctype="multipart/form-data" class="recipe-form">
        <input type="hidden" name="recipeId" value="<%= recipe.getId() %>">
        <input type="hidden" name="version" value="<%= recipe.getVersion() %>">

        <!-- Recipe -->
        <section class="form-card">
            <h2 class="section-title">Informations générales</h2>

            <div class="form-group">
                <label for="title" class="form-label">Titre de la recette *</label>
                <input type="text" id="title" name="title" class="form-control"
                       value="<%= recipe.getName() != null ? recipe.getName() : "" %>" required>
            </div>

            <div class="form-group">
                <label for="description" class="form-label">Description *</label>
                <textarea id="description" name="description" rows="4" class="form-control" required><%= recipe.getDescription() != null ? recipe.getDescription() : "" %></textarea>
            </div>

            <!-- Photo -->
            <div class="form-group">
                <label for="photo" class="form-label">Photo de la recette</label>
                <div class="photo-upload-area">
                    <div class="photo-preview-wrapper">
                        <img id="photoPreview"
                             src="<%= !currentPhotoUrl.isEmpty() ? currentPhotoUrl : contextPath + "/images/default-recipe.jpg" %>"
                             alt="Aperçu de la recette"
                             class="photo-preview">
                    </div>
                    <div class="photo-input-info">
                        <input type="file" id="photo" name="photo" accept="image/png, image/jpeg, image/webp" class="file-input">
                        <p class="form-hint">Laissez vide pour conserver la photo actuelle.</p>
                    </div>
                </div>
            </div>
        </section>

        <!-- Tags -->
        <section class="form-card">
            <h2 class="section-title">Catégories &amp; Tags</h2>
            <div class="tags-grid">
                <% for (Tag tag : allTags) {
                    boolean isChecked = selectedTagIds.contains(tag.getId());
                %>
                <label class="tag-chip">
                    <input type="checkbox" name="tags" value="<%= tag.getId() %>" <%= isChecked ? "checked" : "" %>>
                    <span><%= tag.getName() %></span>
                </label>
                <% } %>
            </div>
        </section>

        <!-- RecipeProducts -->
        <section class="form-card">
            <div class="section-header">
                <h2 class="section-title">Ingrédients</h2>
                <button type="button" id="addIngredientBtn" class="btn-outline btn-sm">+ Ajouter un ingrédient</button>
            </div>

            <div id="ingredientsContainer" class="dynamic-list">
                <%
                    List<RecipeProduct> existingProducts = recipe.getRecipeProducts() != null ? recipe.getRecipeProducts() : List.of();
                    for (RecipeProduct rp : existingProducts) {
                        int selectedProdId = rp.getProduct() != null ? rp.getProduct().getId() : -1;
                        int selectedUnitId = rp.getStockUnit() != null ? rp.getStockUnit().getId() : -1;
                %>
                <div class="ingredient-row">
                    <select name="productIds[]" class="form-control" required>
                        <option value="">-- Produit --</option>
                        <% for (Product p : allProducts) { %>
                        <option value="<%= p.getId() %>" <%= p.getId() == selectedProdId ? "selected" : "" %>>
                            <%= p.getName() %>
                        </option>
                        <% } %>
                    </select>

                    <input type="number" name="quantities[]" class="form-control qty-input"
                           step="any" min="0.01"
                           value="<%= rp.getQuantity() %>" required>

                    <select name="unitIds[]" class="form-control unit-select" required>
                        <% for (StockUnit u : allUnits) { %>
                        <option value="<%= u.getId() %>" <%= u.getId() == selectedUnitId ? "selected" : "" %>>
                            <%= u.getUnitReference() %>
                        </option>
                        <% } %>
                    </select>

                    <button type="button" class="btn-remove" title="Supprimer cet ingrédient" onclick="removeProductRow(this)">&times;</button>
                </div>
                <% } %>
            </div>
        </section>

        <!-- Steps -->
        <section class="form-card">
            <div class="section-header">
                <h2 class="section-title">Étapes de préparation</h2>
                <button type="button" id="addStepBtn" class="btn-outline btn-sm">+ Ajouter une étape</button>
            </div>

            <div id="stepsContainer" class="dynamic-list">
                <%
                    List<Step> existingSteps = recipe.getSteps() != null ? recipe.getSteps() : List.of();
                    int stepIndex = 1;
                    for (Step step : existingSteps) {
                %>
                <div class="step-row">
                    <span class="step-badge"><%= stepIndex++ %></span>
                    <textarea name="steps[]" rows="2" class="form-control" placeholder="Décrivez cette étape..." required><%= step.getInstruction() != null ? step.getInstruction() : "" %></textarea>
                    <button type="button" class="btn-remove" title="Supprimer cette étape" onclick="removeStepRow(this)">&times;</button>
                </div>
                <% } %>
            </div>
        </section>

        <div class="form-footer">
            <a href="<%= contextPath %>/recipes/mine" class="btn-outline">Annuler</a>
            <button type="submit" name="statusId" value="1" class="btn-outline">
                Sauvegarder comme brouillon
            </button>
            <button type="submit" name="statusId" value="2" class="btn-terracotta">
                Demander l'approbation
            </button>
        </div>
    </form>
</div>

<!-- Templates -->
<template id="ingredientRowTemplate">
    <div class="ingredient-row">
        <select name="productIds[]" class="form-control" required>
            <option value="">-- Produit --</option>
            <% for (Product p : allProducts) { %>
            <option value="<%= p.getId() %>"><%= p.getName() %></option>
            <% } %>
        </select>

        <input type="number" name="quantities[]" class="form-control qty-input" step="any" min="0.01" value="1" required>

        <select name="unitIds[]" class="form-control unit-select" required>
            <% for (StockUnit u : allUnits) { %>
            <option value="<%= u.getId() %>"><%= u.getUnitReference() %></option>
            <% } %>
        </select>

        <button type="button" class="btn-remove" title="Supprimer cet ingrédient" onclick="removeProductRow(this)">&times;</button>
    </div>
</template>

<template id="stepRowTemplate">
    <div class="step-row">
        <span class="step-badge">1</span>
        <textarea name="steps[]" rows="2" class="form-control" placeholder="Décrivez cette étape..." required></textarea>
        <button type="button" class="btn-remove" title="Supprimer cette étape" onclick="removeStepRow(this)">&times;</button>
    </div>
</template>

</body>
</html>