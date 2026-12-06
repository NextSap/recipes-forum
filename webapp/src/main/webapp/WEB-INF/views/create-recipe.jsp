<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="be.lesdalton.models.Tag" %>
<%@ page import="be.lesdalton.models.Product" %>
<%@ page import="java.util.ArrayList" %>

<%
    Object tagsObject = request.getAttribute("tags");
    Object productsObject = request.getAttribute("products");
    List<Tag> tags = tagsObject != null ? (List<Tag>) tagsObject : new ArrayList<>();
    List<Product> products = productsObject != null ? (List<Product>) productsObject : new ArrayList<>();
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

    <link rel="stylesheet" href="<%= contextPath %>/src/main/webapp/styles/create-recipe.css">
    <script src="<%= contextPath %>/js/create-recipe.js" defer></script>
</head>
<body>

<div class="container">
    <a href="<%= contextPath %>/my-recipes" class="back-link">
        &larr; Mes recettes
    </a>

    <header class="page-header">
        <h1 class="page-title">Une nouvelle recette</h1>
    </header>

    <div class="form-card">
        <form id="recipeForm" action="<%= contextPath %>/recipes/save" method="post" enctype="multipart/form-data">

            <!-- Title -->
            <div class="form-group">
                <label for="title" class="form-label">Titre *</label>
                <input type="text" id="title" name="title" required>
            </div>

            <!-- Description -->
            <div class="form-group">
                <label for="description" class="form-label">Description</label>
                <textarea id="description" name="description" rows="3"></textarea>
            </div>

            <!-- Tags -->
            <div class="form-group">
                <label class="form-label">Tags * (au moins un)</label>
                <div class="tags-grid">
                    <%
                        for (Tag tag : tags) {
                            boolean isChecked = false;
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
                <div id="productsContainer" class="dynamic-list"></div>
                <div class="button-container">
                    <button type="button" class="btn-secondary" onclick="addProductRow()">+ Ajouter un ingrédient
                    </button>
                    <button type="button" class="btn-secondary" onclick="toggleQuickAdd('newProductBox')">+ Nouvel
                        ingrédient
                    </button>
                </div>

                <!-- New product in database -->
                <form id="newProductForm" class="quick-add-box" style="display: none; margin-top: 12px;"
                      action="<%= contextPath %>/products/save" method="post">
                    <input type="text" id="newProductName" placeholder="Nom (ex: Farine d'épeautre)"/>
                    <input type="text" id="newProductUnit" placeholder="Unité de mesure"/>
                    <button type="submit" form="newProductForm" class="btn-secondary">
                        Créer et sélectionner
                    </button>
                </form>
            </div>

            <!-- Steps -->
            <div class="form-group">
                <label class="form-label">Étapes</label>
                <div id="stepsContainer" class="dynamic-list"></div>
                <button type="button" class="btn-secondary" onclick="addStepRow()">+ Ajouter une étape
                </button>
            </div>

            <!-- Submit button -->
            <div class="form-actions">
                <button type="submit" class="btn-primary">Enregistrer le brouillon</button>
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
            <%= product.getName() %>
        </option>
        <%
            }
        %>
    </select>
</template>

</body>
</html>