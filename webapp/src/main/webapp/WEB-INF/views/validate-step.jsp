<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.Set" %>
<%@ page import="java.util.Collections" %>
<%@ page import="be.lesdalton.models.*" %>

<%
    Recipe recipe = (Recipe) request.getAttribute("recipe");
    String error = (String) request.getAttribute("error");
    String success = (String) request.getAttribute("success");
    String contextPath = request.getContextPath();

    @SuppressWarnings("unchecked")
    Set<Integer> selectedProductIds = (Set<Integer>) request.getAttribute("selectedProductIds");
    if (selectedProductIds == null) {
        selectedProductIds = Collections.emptySet();
    }

    @SuppressWarnings("unchecked")
    Set<Integer> selectedStepIds = (Set<Integer>) request.getAttribute("selectedStepIds");
    if (selectedStepIds == null) {
        selectedStepIds = Collections.emptySet();
    }

    List<RecipeProduct> ingredients = (recipe != null && recipe.getRecipeProducts() != null)
            ? recipe.getRecipeProducts()
            : Collections.emptyList();

    List<Step> steps = (recipe != null && recipe.getSteps() != null)
            ? recipe.getSteps()
            : Collections.emptyList();

    String recipeName = (recipe != null && recipe.getName() != null) ? recipe.getName() : "Recette";
    String recipeDescription = (recipe != null && recipe.getDescription() != null && !recipe.getDescription().isBlank())
            ? recipe.getDescription()
            : null;

    String photoBase64 = (recipe != null) ? recipe.photoBase64() : null;
    String photoUrl = (photoBase64 != null && !photoBase64.isBlank())
            ? "data:image/jpeg;base64," + photoBase64
            : null;
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Validation — <%= recipeName %></title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600&family=Playfair+Display:wght@700&display=swap"
          rel="stylesheet">

    <link rel="stylesheet" href="<%= contextPath %>/styles/validate-recipes.css">
</head>
<body>

<div class="page-wrapper">
    <!-- Top Header -->
    <header class="mod-header">
        <div>
            <span class="eyebrow">MODÉRATION</span>
            <h1 class="page-title"><%= recipeName %></h1>
        </div>
        <div>
            <a href="<%= contextPath %>/modo/recipes" class="btn-outline">Retour à la liste</a>
        </div>
    </header>

    <!-- Error message -->
    <% if (error != null) { %>
    <div class="alert"><%= error %></div>
    <% } %>
    <!-- success message -->
    <% if (success != null) { %>
    <div class="success"><%= success %></div>
    <% } %>

    <% if (recipe != null) { %>
    <!-- picture and description -->
    <section class="mod-section">
        <article class="recipe-card">
            <%if (photoUrl != null) {%>
            <img src="<%= photoUrl %>" alt="<%= recipeName %>" class="recipe-photo">
            <%}%>
            <div class="recipe-info">
                <h2 class="recipe-title"><%= recipeName %></h2>
                <% if (recipeDescription != null) { %>
                <p class="recipe-description"><%= recipeDescription %></p>
                <% } else { %>
                <p class="recipe-description">Aucune description fournie.</p>
                <% } %>
            </div>
        </article>
    </section>

    <form id="validateStepForm" method="post" action="<%= contextPath %>/modo/recipes/steps">
        <input type="hidden" name="recipeId" value="<%= recipe.getId() %>">

        <!-- product -->
        <section class="mod-section">
            <h2 class="section-title">Ingrédients</h2>

            <% if (ingredients.isEmpty()) { %>
            <div class="empty-state">Aucun ingrédient à vérifier.</div>
            <% } else { %>
            <div class="recipes-list">
                <% for (int i = 0; i < ingredients.size(); i++) {
                    RecipeProduct ing = ingredients.get(i);
                    int orderNum = ing.getOrderNumber();
                    boolean checked = selectedProductIds.contains(orderNum);
                %>
                <article class="recipe-card">
                    <div class="card-check">
                        <input type="checkbox"
                               class="recipe-checkbox"
                               name="inValidIngredients"
                               value="<%= orderNum %>"
                            <%= checked ? "checked" : "" %>>
                    </div>
                    <div class="recipe-info">
                        <span class="recipe-title"><%= ing.getProduct().getName()%>,
                                                    <%= ing.getQuantity()%>
                                                    <%= ing.getStockUnit().getUnitReference()%></span>
                    </div>
                </article>
                <% } %>
            </div>
            <% } %>
        </section>

        <!-- steps -->
        <section class="mod-section">
            <h2 class="section-title">Étapes</h2>

            <% if (steps.isEmpty()) { %>
            <div class="empty-state">Aucune étape à vérifier.</div>
            <% } else { %>
            <div class="recipes-list">
                <% for (int i = 0; i < steps.size(); i++) {
                    Step step = steps.get(i);
                    int orderNum = step.getOrderNumber();
                    boolean checked = selectedStepIds.contains(orderNum);
                %>
                <article class="recipe-card">
                    <div class="card-check">
                        <input type="checkbox"
                               class="recipe-checkbox"
                               name="inValidSteps"
                               value="<%= orderNum %>"
                            <%= checked ? "checked" : "" %>>
                    </div>
                    <div class="recipe-info">
                        <span class="status-pill">Étape <%= orderNum %></span>
                        <p class="recipe-title"><%= step.getInstruction() %></p>
                    </div>
                </article>
                <% } %>
            </div>
            <% } %>
        </section>

        <!-- btn -->
        <div class="batch-actions form-actions">
            <button type="submit" name="action" value="refuse" class="btn-terracotta">
                Séléctionner les éléments à rejeter
            </button>
            <button type="submit" name="action" value="clear" class="btn-outline">
                Effacer la selection
            </button>

        </div>
    </form>
    <% } %>
</div>
</body>
</html>