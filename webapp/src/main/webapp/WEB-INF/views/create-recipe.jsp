<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="be.lesdalton.models.Tag" %>
<%@ page import="be.lesdalton.models.Product" %>
<%@ page import="java.util.ArrayList" %>
<%@ page import="be.lesdalton.models.StockUnit" %>
<%@ page import="be.lesdalton.dto.RecipeCreateRequestDto" %>
<%@ page import="be.lesdalton.dto.RecipeProductDto" %>
<%@ page import="be.lesdalton.dto.StepDto" %>
<%@ page import="java.util.Comparator" %>
<%@ page import="be.lesdalton.webapp.utils.HtmlUtils" %>

<%
    Object tagsObject = request.getAttribute("tags");
    Object productsObject = request.getAttribute("products");
    Object stockUnitsObject = request.getAttribute("stockUnits");
    Object draftRecipeObject = session.getAttribute("draftRecipe");
    Object errorObject = request.getAttribute("error");

    List<Tag> tags = tagsObject != null ? (List<Tag>) tagsObject : new ArrayList<>();
    List<Product> products = productsObject != null ? (List<Product>) productsObject : new ArrayList<>();
    List<StockUnit> stockUnits = stockUnitsObject != null ? (List<StockUnit>) stockUnitsObject : new ArrayList<>();
    RecipeCreateRequestDto draftRecipe = draftRecipeObject != null ? (RecipeCreateRequestDto) draftRecipeObject : null;
    String errorMessage = errorObject != null ? (String) errorObject : "";

    String draftTitle = (draftRecipe != null && draftRecipe.getName() != null) ? draftRecipe.getName() : "";
    String draftDescription = (draftRecipe != null && draftRecipe.getDescription() != null) ? draftRecipe.getDescription() : "";
    List<Integer> draftTagIds = (draftRecipe != null && draftRecipe.getTagsIds() != null) ? draftRecipe.getTagsIds() : new ArrayList<>();
    List<RecipeProductDto> draftProducts = (draftRecipe != null && draftRecipe.getRecipeProducts() != null) ? draftRecipe.getRecipeProducts() : new ArrayList<>();
    List<StepDto> draftSteps = (draftRecipe != null && draftRecipe.getSteps() != null) ? new ArrayList<>(draftRecipe.getSteps()) : new ArrayList<>();
    draftSteps.sort(Comparator.comparingInt(StepDto::getOrderNumber));

    String contextPath = request.getContextPath();
%>

<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><%= "Une nouvelle recette" %>
    </title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600&family=Playfair+Display:wght@700&display=swap"
          rel="stylesheet">

    <link rel="stylesheet" href="<%= contextPath %>/styles/create-recipe.css">
    <script src="<%= contextPath %>/js/create-recipe.js" defer></script>
</head>
<body>

<div class="container">
    <a href="<%= contextPath %>/recipes/mine" class="back-link">
        &larr; Mes recettes
    </a>

    <header class="page-header">
        <h1 class="page-title">Une nouvelle recette</h1>
    </header>

    <div class="form-card">
        <form id="recipeForm" method="post" enctype="multipart/form-data">

            <!-- Title -->
            <div class="form-group">
                <label for="title" class="form-label">Titre *</label>
                <input type="text" id="title" name="title" value="<%= draftTitle %>" required>
            </div>

            <!-- Description -->
            <div class="form-group">
                <label for="description" class="form-label">Description</label>
                <textarea id="description" name="description" rows="3"><%= draftDescription %></textarea>
            </div>

            <!-- Photo -->
            <div class="form-group">
                <label for="photo" class="form-label">Photo de la recette</label>
                <input type="file" id="photo" name="photo" accept="image/png, image/jpeg, image/webp">
            </div>

            <!-- Tags -->
            <div class="form-group">
                <label class="form-label">Tags * (au moins un)</label>
                <div class="tags-grid">
                    <%
                        for (Tag tag : tags) {
                            boolean isChecked = draftTagIds.contains(tag.getId());
                    %>
                    <label class="tag-pill">
                        <input type="checkbox" name="tags"
                               value="<%= tag.getId() %>" <%= isChecked ? "checked" : "" %>>
                        <%= tag.getName() %>
                    </label>
                    <%
                        }
                    %>
                </div>
            </div>

            <!-- Products -->
            <div class="form-group">
                <label class="form-label">Ingrédients</label>
                <div id="productsContainer" class="dynamic-list">
                    <%
                        for (RecipeProductDto rp : draftProducts) {
                    %>
                    <div class="product-row">
                        <select name="productIds[]">
                            <option value="">Choisir un ingrédient</option>
                            <%
                                for (Product product : products) {
                                    boolean selected = rp.getProductId() == product.getId();
                            %>
                            <option value="<%= product.getId() %>" <%= selected ? "selected" : "" %>>
                                <%= HtmlUtils.escape(product.getName()) %>
                            </option>
                            <%
                                }
                            %>
                        </select>

                        <input type="number" name="quantities[]" class="quantity-input"
                               min="0.001" step="any"
                               value="<%= rp.getQuantity() != 0 ? rp.getQuantity() : 1 %>">

                        <select name="unitIds[]">
                            <option value="">Unité</option>
                            <%
                                for (StockUnit unit : stockUnits) {
                                    boolean selected = rp.getStockUnitId() == unit.getId();
                            %>
                            <option value="<%= unit.getId() %>" <%= selected ? "selected" : "" %>>
                                <%= unit.getUnitReference() %>
                            </option>
                            <%
                                }
                            %>
                        </select>

                        <button type="button" class="btn-remove" onclick="removeProductRow(this)" title="Supprimer">&times;</button>
                    </div>
                    <%
                        }
                    %>
                </div>
                <div class="button-container">
                    <button type="button" class="btn-secondary" onclick="addProductRow()">+ Ajouter un ingrédient
                    </button>
                    <button type="button" class="btn-secondary" onclick="toggleQuickAdd('newProductBox')">+ Nouvel
                        ingrédient
                    </button>
                </div>

                <!-- New product in database (sent with fetch, see create-recipe.js) -->
                <div id="newProductBox" class="quick-add-box" style="display: none; margin-top: 12px;"
                     data-url="<%= contextPath %>/recipes/products">
                    <input type="text" id="newProductName" maxlength="150" placeholder="Nom (ex: Farine d'épeautre)"
                           onkeydown="if (event.key === 'Enter') { event.preventDefault(); createProduct(); }"/>
                    <button type="button" id="newProductButton" class="btn-secondary" onclick="createProduct()">
                        Créer et sélectionner
                    </button>
                </div>
                <p id="newProductError" class="error-banner" style="display: none;"></p>
            </div>

            <!-- Steps -->
            <div class="form-group">
                <label class="form-label">Étapes</label>
                <div id="stepsContainer" class="dynamic-list">
                    <%
                        int stepIndex = 1;
                        for (StepDto step : draftSteps) {
                    %>
                    <div class="step-row">
                        <span class="step-number"><%= stepIndex++ %></span>
                        <textarea name="steps[]" class="step-textarea" rows="2"><%= step.getInstruction() != null ? step.getInstruction() : "" %></textarea>
                        <button type="button" class="btn-remove" onclick="removeStepRow(this)" title="Supprimer">&times;</button>
                    </div>
                    <%
                        }
                    %>
                </div>
                <button type="button" class="btn-secondary" onclick="addStepRow()">+ Ajouter une étape
                </button>
            </div>

            <!-- Submit button -->
            <div class="form-actions">
                <button type="submit" class="btn-primary">Enregistrer le brouillon</button>
                <p id="formErrorBox" class="error-banner" style="display: <%= errorMessage.isEmpty() ? "none" : "block"%>"><%= errorMessage %></p>
            </div>

        </form>
    </div>
</div>

<!-- Add product template -->
<template id="productSelectTemplate">
    <select name="productIds[]">
        <option value="">Choisir un ingrédient</option>
        <%
            for (Product product : products) {
        %>
        <option value="<%= product.getId() %>">
            <%= HtmlUtils.escape(product.getName()) %>
        </option>
        <%
            }
        %>
    </select>
</template>

<!-- Add stock unit template -->
<template id="unitSelectTemplate">
    <select name="unitIds[]">
        <option value="">Unité</option>
        <%
            for (StockUnit unit : stockUnits) {
        %>
        <option value="<%= unit.getId() %>">
            <%= unit.getUnitReference() %>
        </option>
        <%
            }
        %>
    </select>
</template>

</body>
</html>