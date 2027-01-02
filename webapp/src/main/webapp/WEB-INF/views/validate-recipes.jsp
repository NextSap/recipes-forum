<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.ArrayList" %>
<%@ page import="java.util.Collection" %>
<%@ page import="java.util.Collections" %>
<%@ page import="be.lesdalton.dto.RecipeSummaryDto" %>

<%
    Object pendingObject = request.getAttribute("pendingRecipes");
    List<RecipeSummaryDto> pendingRecipes = pendingObject != null ? (List<RecipeSummaryDto>) pendingObject : new ArrayList<>();

    Object pendingRecipeSeen = request.getAttribute("recipeSeenIds");
    Collection<?> recipeSeenIds = pendingRecipeSeen instanceof Collection<?>
            ? (Collection<?>) pendingRecipeSeen
            : Collections.emptyList();

    String flashMessage = (String) request.getAttribute("flashMessage");
    String success = (String) request.getAttribute("success");

    String contextPath = request.getContextPath();
%>

<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Administration — Modération</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600&family=Playfair+Display:wght@700&display=swap"
          rel="stylesheet">

    <link rel="stylesheet" href="<%= contextPath %>/styles/validate-recipes.css">
    <script src="<%= contextPath %>/js/validate-recipes.js" defer></script>
</head>
<body>

<div class="page-wrapper">
    <!-- Top Header -->
    <header class="mod-header">
        <div>
            <span class="eyebrow">ADMINISTRATION</span>
            <h1 class="page-title">Modération</h1>
        </div>
    </header>

    <a href="<%= contextPath %>/recipes" class="back-link">
        &larr; recettes
    </a>

    <!-- Flash message -->
    <% if (flashMessage != null) { %>
    <div class="alert"><%= flashMessage %></div>
    <% } %>

    <% if (success != null) { %>
    <div class="success"><%= success %></div>
    <% } %>

    <form id="moderationForm" method="post">
        <input type="hidden" name="action" id="actionInput" value="">

        <!-- Batch Action Bar -->
        <div class="batch-actions" data-has-partial-selections="<%= !recipeSeenIds.isEmpty() %>">
            <button type="button" id="btnPublishSelected" class="btn-terracotta" disabled>
                Publier la sélection
            </button>
            <button type="button" id="btnRejectSelected" class="btn-outline" disabled>
                Rejeter la sélection
            </button>
            <p>Recettes sélectionnées (<span id="selectedCount">0</span>)</p>
        </div>

        <!-- Recipes List -->
        <div class="recipes-list">
            <%
                if (pendingRecipes.isEmpty()) {
            %>
            <div class="empty-state">
                Aucune recette en attente de validation pour le moment.
            </div>
            <%
            } else {
                for (RecipeSummaryDto recipe : pendingRecipes) {
                    String photoUrl = (recipe.photoBase64() != null && !recipe.photoBase64().isBlank())
                            ? "data:image/jpeg;base64," + recipe.photoBase64()
                            : contextPath + "/images/default-recipe.jpg";
                    boolean hasPartialSelection = recipeSeenIds.contains(recipe.id());
                    String statusLabel = "TO_VALIDATE".equals(recipe.statusName()) ? "À valider" : "";
            %>
            <article class="recipe-card">
                <!-- Checkbox -->
                <div class="card-check">
                    <input type="checkbox"
                           class="recipe-checkbox"
                           name="selectedIds"
                           value="<%= recipe.id() %>"
                        <% if (hasPartialSelection) { %>
                           checked
                           onclick="return false;" aria-readonly="true" data-locked="true"
                        <% } %>>
                </div>

                <!-- Photo -->
                <img src="<%= photoUrl %>" alt="<%= recipe.name() %>" class="recipe-photo">

                <!-- Info -->
                <div class="recipe-info">
                    <span class="status-pill"><%= statusLabel %></span>
                    <h2 class="recipe-title"><%= recipe.name() %></h2>
                    <p class="recipe-author">Par <%= recipe.userFirstname() + " " + recipe.userLastname() %></p>
                </div>

                <!-- Actions -->
                <div class="card-actions">
                    <% if (hasPartialSelection) { %>
                    <p class="status-note">Éléments sélectionnés à rejeter</p>
                    <% } %>
                    <a href="<%= contextPath %>/modo/recipes/steps?id=<%= recipe.id() %>" class="btn-outline">
                        Consulter
                    </a>
                </div>
            </article>
            <%
                    }
                }
            %>
        </div>
    </form>
</div>

</body>
</html>