<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="be.lesdalton.models.RecipeSearchCriteria" %>
<%@ page import="be.lesdalton.models.Tag" %>
<%@ page import="java.util.List" %>
<%@ page import="be.lesdalton.webapp.utils.HtmlUtils" %>

<%
    String ctx = request.getContextPath();

    RecipeSearchCriteria criteria = (RecipeSearchCriteria) request.getAttribute("criteria");
    List<Tag> availableTags = (List<Tag>) request.getAttribute("availableTags");

    String flashMessage = (String) request.getAttribute("flashMessage");

    String keyword = (criteria != null && criteria.getKeyword() != null) ? criteria.getKeyword() : "";
    String author = (criteria != null && criteria.getAuthor() != null) ? criteria.getAuthor() : "";
    String fullText = (criteria != null && criteria.getFullText() != null) ? criteria.getFullText() : "";
    String publishedFrom = (criteria != null && criteria.getPublishedFrom() != null) ? criteria.getPublishedFrom().toString() : "";
    String sortBy = (criteria != null && criteria.getSortBy() != null) ? criteria.getSortBy().name() : "";
    String sortDir = (criteria != null && criteria.getSortDir() != null) ? criteria.getSortDir().name() : "";
    List<Integer> selectedTagIds = (criteria != null && criteria.getTagIds() != null) ? criteria.getTagIds() : List.of();
    String ingredientsInput = (criteria != null && criteria.getIngredients() != null && !criteria.getIngredients().isEmpty()) ? String.join(", ", criteria.getIngredients()) : "";
    boolean canFilterByStatus = Boolean.TRUE.equals(request.getAttribute("canFilterByStatus"));
    String status = (criteria != null && criteria.getStatus() != null) ? criteria.getStatus() : "";

    int activeAdvancedCount = 0;
    if (!author.isBlank()) activeAdvancedCount++;
    if (!fullText.isBlank()) activeAdvancedCount++;
    if (!publishedFrom.isBlank()) activeAdvancedCount++;
    if (canFilterByStatus && !status.isBlank()) activeAdvancedCount++;
    activeAdvancedCount += selectedTagIds.size();

    String modeParam = request.getParameter("mode");
    boolean isAdvanced = "advanced".equals(modeParam) || (modeParam == null && activeAdvancedCount > 0);
%>

<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Explorer les recettes — À table.</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&family=Playfair+Display:wght@700&display=swap"
          rel="stylesheet">
    <link rel="stylesheet" href="<%= ctx %>/styles/app.css">
    <link rel="stylesheet" href="<%= ctx %>/styles/view-all-recipe.css">
    <link rel="stylesheet" href="<%= ctx %>/styles/explore-recipes.css">
    <link rel="stylesheet" href="<%= ctx %>/styles/responsive.css">
    <script src="<%= ctx %>/js/explore-recipes.js" defer></script>
</head>
<body>
<jsp:include page="/WEB-INF/views/partials/header.jsp"/>

<main class="container">
    <section class="recipes-head">
        <p class="eyebrow">Catalogue</p>
        <h1 class="page-title">Explorer les recettes</h1>
        <p class="explore-subtitle">Recherchez une recette par nom, par ingrédients ou affinez votre sélection avec les
            filtres avancés.</p>
    </section>

    <form id="searchForm" method="get" action="<%= ctx %>/recipes/explore" class="search-form">
        <section class="search-card" aria-label="Filtres de recherche">
            <input type="hidden" id="searchModeInput" name="mode" value="<%= isAdvanced ? "advanced" : "simple" %>">

            <div class="search-card__top">
                <div class="mode-switch" role="group" aria-label="Mode de recherche">
                    <button type="button" class="mode-switch__btn <%= !isAdvanced ? "is-active" : "" %>"
                            data-mode="simple">
                        Recherche simple
                    </button>
                    <button type="button" class="mode-switch__btn <%= isAdvanced ? "is-active" : "" %>"
                            data-mode="advanced">
                        Recherche avancée
                        <% if (activeAdvancedCount > 0) { %>
                        <span class="filter-count"><%= activeAdvancedCount %></span>
                        <% } %>
                    </button>
                </div>
                <a href="<%= ctx %>/recipes/explore" class="reset-link">Réinitialiser les filtres</a>
            </div>

            <div class="search-bar-row">
                <label for="keyword" class="sr-only">Nom de la recette</label>
                <input type="text" id="keyword" name="keyword" class="form-input"
                       placeholder="Nom de la recette (ex : Tarte aux pommes)..."
                       value="<%= HtmlUtils.escape(keyword) %>">

                <label for="ingredient" class="sr-only">Ingrédients</label>
                <input type="text" id="ingredient" name="ingredient" class="form-input"
                       placeholder="Ingrédients (ex : farine, pomme, sucre)"
                       value="<%= HtmlUtils.escape(ingredientsInput) %>">

                <button type="submit" class="btn-primary">Rechercher</button>
            </div>

            <div id="advancedFields" class="advanced-panel" <%= isAdvanced ? "" : "hidden" %>>
                <div class="advanced-grid">
                    <div class="filter-group">
                        <label for="author" class="filter-label">Auteur</label>
                        <input type="text" id="author" name="author" class="form-input"
                               placeholder="Nom, prénom ou email..."
                               value="<%= HtmlUtils.escape(author) %>">
                    </div>

                    <div class="filter-group">
                        <label for="fullText" class="filter-label">Dans la description ou les étapes</label>
                        <input type="text" id="fullText" name="fullText" class="form-input"
                               placeholder="Mot-clé dans la préparation..."
                               value="<%= HtmlUtils.escape(fullText) %>">
                    </div>

                    <div class="filter-group">
                        <label for="publishedFrom" class="filter-label">Publiée à partir du</label>
                        <input type="date" id="publishedFrom" name="publishedFrom" class="form-input"
                               value="<%= HtmlUtils.escape(publishedFrom) %>">
                    </div>

                    <div class="filter-group">
                        <label for="sortBy" class="filter-label">Trier par</label>
                        <div class="sort-pair">
                            <select id="sortBy" name="sortBy" class="form-input">
                                <option value="PUBLICATION_DATE" <%= "PUBLICATION_DATE".equals(sortBy) ? "selected" : "" %>>
                                    Date de publication
                                </option>
                                <option value="CREATION_DATE" <%= "CREATION_DATE".equals(sortBy) ? "selected" : "" %>>
                                    Date de création
                                </option>
                                <option value="VIEWS" <%= "VIEWS".equals(sortBy) ? "selected" : "" %>>Nombre de vues
                                </option>
                                <option value="TITLE" <%= "TITLE".equals(sortBy) ? "selected" : "" %>>Nom</option>
                                <option value="AUTHOR" <%= "AUTHOR".equals(sortBy) ? "selected" : "" %>>Auteur</option>
                            </select>
                            <select id="sortDir" name="sortDir" class="form-input" aria-label="Sens de tri">
                                <option value="DESC" <%= "DESC".equals(sortDir) ? "selected" : "" %>>Décroissant
                                </option>
                                <option value="ASC" <%= "ASC".equals(sortDir) ? "selected" : "" %>>Croissant</option>
                            </select>
                        </div>
                    </div>

                    <% if (canFilterByStatus) { %>
                    <div class="filter-group">
                        <label for="status" class="filter-label">Statut</label>
                        <select id="status" name="status" class="form-input">
                            <option value="" <%= status.isEmpty() ? "selected" : "" %>>Tous</option>
                            <option value="PUBLISHED" <%= "PUBLISHED".equals(status) ? "selected" : "" %>>Publiées
                            </option>
                            <option value="TO_VALIDATE" <%= "TO_VALIDATE".equals(status) ? "selected" : "" %>>À
                                valider
                            </option>
                            <option value="REJECTED" <%= "REJECTED".equals(status) ? "selected" : "" %>>Refusées
                            </option>
                            <option value="ARCHIVED" <%= "ARCHIVED".equals(status) ? "selected" : "" %>>Archivées
                            </option>
                        </select>
                    </div>
                    <% } %>
                </div>

                <% if (availableTags != null && !availableTags.isEmpty()) { %>
                <div class="filter-group filter-group--tags">
                    <span class="filter-label">Familles</span>
                    <div class="tags-pills">
                        <% for (Tag tag : availableTags) {
                            boolean checked = selectedTagIds.contains(tag.getId());
                        %>
                        <label class="tag-pill <%= checked ? "is-checked" : "" %>">
                            <input type="checkbox" name="tagId"
                                   value="<%= tag.getId() %>" <%= checked ? "checked" : "" %>>
                            <span><%= HtmlUtils.escape(tag.getName()) %></span>
                        </label>
                        <% } %>
                    </div>
                </div>
                <% } %>
            </div>
        </section>
    </form>

    <% if (flashMessage != null && !flashMessage.isBlank()) { %>
    <p class="message"><%= flashMessage %>
    </p>
    <% } %>

    <jsp:include page="/WEB-INF/views/partials/recipes-grid.jsp"/>
</main>

<jsp:include page="/WEB-INF/views/partials/footer.jsp"/>
</body>
</html>