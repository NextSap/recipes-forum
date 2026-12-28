<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="be.lesdalton.models.Recipe" %>
<%@ page import="be.lesdalton.models.RecipePage" %>
<%@ page import="be.lesdalton.models.Tag" %>
<%@ page import="be.lesdalton.models.Status" %>
<%@ page import="be.lesdalton.models.RecipeSearchCriteria" %>
<%@ page import="java.util.Base64" %>
<%@ page import="java.util.List" %>
<%!
private static String formatStatusLabel(Object statusObj) {
    if (statusObj == null) {
        return "";
    }
    return switch (statusObj.toString().toUpperCase()) {
        case "PUBLISHED" -> "Publiée";
        case "TO_VALIDATE" -> "À valider";
        case "REJECTED" -> "Refusée";
        case "ARCHIVED" -> "Archivée";
        case "DRAFT" -> "Brouillon";
        default -> statusObj.toString();
    };
}

private static String formatStatusCss(Object statusObj) {
    if (statusObj == null) {
        return "";
    }
    return switch (statusObj.toString().toUpperCase()) {
        case "PUBLISHED" -> "status-badge--published";
        case "TO_VALIDATE" -> "status-badge--pending";
        case "REJECTED" -> "status-badge--rejected";
        case "ARCHIVED" -> "status-badge--archived";
        default -> "";
    };
}
%>
<%
String ctx = request.getContextPath();
String mode = (String) request.getAttribute("mode");
boolean isAdvanced = "advanced".equals(mode);

RecipeSearchCriteria criteria = (RecipeSearchCriteria) request.getAttribute("criteria");
RecipePage recipePage = (RecipePage) request.getAttribute("recipePage");
List<Tag> availableTags = (List<Tag>) request.getAttribute("availableTags");
    String error = (String) request.getAttribute("error");
    String flashMessage = (String) request.getAttribute("flashMessage");

    boolean isLoggedIn = (session != null && session.getAttribute("apiKey") != null);

    String keyword = (criteria != null && criteria.getKeyword() != null) ? criteria.getKeyword() : "";
    String author = (criteria != null && criteria.getAuthor() != null) ? criteria.getAuthor() : "";
    String fullText = (criteria != null && criteria.getFullText() != null) ? criteria.getFullText() : "";
    String publishedFrom = (criteria != null && criteria.getPublishedFrom() != null) ? criteria.getPublishedFrom().toString() : "";
    String status = (criteria != null && criteria.getStatus() != null) ? criteria.getStatus() : "";
    String sortBy = (criteria != null && criteria.getSortBy() != null) ? criteria.getSortBy().name() : "DATE";
    String sortDir = (criteria != null && criteria.getSortDir() != null) ? criteria.getSortDir().name() : "DESC";
    List<Integer> selectedTagIds = (criteria != null && criteria.getTagIds() != null) ? criteria.getTagIds() : List.of();
        String ingredientsInput = (criteria != null && criteria.getIngredients() != null)
        ? String.join(", ", criteria.getIngredients())
        : "";

        int activeAdvancedCount = 0;
        if (!author.isBlank()) activeAdvancedCount++;
        if (!fullText.isBlank()) activeAdvancedCount++;
        if (!publishedFrom.isBlank()) activeAdvancedCount++;
        if (!status.isBlank()) activeAdvancedCount++;
        activeAdvancedCount += selectedTagIds.size();
        %>
        <!DOCTYPE html>
        <html lang="fr">
        <head>
            <meta charset="UTF-8">
            <meta name="viewport" content="width=device-width, initial-scale=1.0">
            <title>Explorer les recettes — À table.</title>
            <link rel="preconnect" href="https://fonts.googleapis.com">
            <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
            <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600&family=Playfair+Display:wght@700&display=swap"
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
                <p class="eyebrow">Catalogue culinaire</p>
                <h1 class="page-title">Explorer les recettes</h1>
                <p class="explore-subtitle">
                    Recherchez une recette par nom, par ingrédients ou affinez votre sélection avec les filtres avancés.
                </p>
            </section>

            <section class="search-card" aria-label="Recherche et filtres">
                <form id="searchForm" method="get" action="<%= ctx %>/recipes/explore" class="search-form">
                    <input type="hidden" id="searchModeInput" name="mode" value="<%= isAdvanced ? "advanced" : "simple" %>">

                    <div class="search-card__top">
                        <div class="mode-switch" role="group" aria-label="Mode de recherche">
                            <button type="button"
                                    class="mode-switch__btn <%= !isAdvanced ? "is-active" : "" %>"
                            data-mode="simple">
                            Recherche simple
                            </button>
                            <button type="button"
                                    class="mode-switch__btn <%= isAdvanced ? "is-active" : "" %>"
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
                        <div class="search-field">
                            <label for="keyword" class="sr-only">Nom de la recette</label>
                            <input type="text"
                                   id="keyword"
                                   name="keyword"
                                   class="form-input"
                                   placeholder="Nom de la recette (ex : Tarte aux pommes)..."
                                   value="<%= keyword %>">
                        </div>

                        <div class="search-field">
                            <label for="ingredient" class="sr-only">Ingrédients</label>
                            <input type="text"
                                   id="ingredient"
                                   name="ingredient"
                                   class="form-input"
                                   placeholder="Ingrédients (ex : farine, pomme, sucre)"
                                   value="<%= ingredientsInput %>">
                        </div>

                        <button type="submit" class="btn-primary">Rechercher</button>
                    </div>

                    <div id="advancedFields" class="advanced-panel" <%= isAdvanced ? "" : "hidden" %>>
                    <div class="advanced-grid">
                        <div class="filter-group">
                            <label for="author" class="filter-label">Auteur</label>
                            <input type="text"
                                   id="author"
                                   name="author"
                                   class="form-input"
                                   placeholder="Nom, prénom ou email..."
                                   value="<%= author %>">
                        </div>

                        <div class="filter-group">
                            <label for="fullText" class="filter-label">Dans la description ou les étapes</label>
                            <input type="text"
                                   id="fullText"
                                   name="fullText"
                                   class="form-input"
                                   placeholder="Mot-clé dans la préparation..."
                                   value="<%= fullText %>">
                        </div>

                        <div class="filter-group">
                            <label for="publishedFrom" class="filter-label">Publiée à partir du</label>
                            <input type="date"
                                   id="publishedFrom"
                                   name="publishedFrom"
                                   class="form-input"
                                   value="<%= publishedFrom %>">
                        </div>

                        <%-- TODO: Replace with if(isStaff) when the role will be reachable in the session --%>
                        <% if (isLoggedIn) { %>
                        <div class="filter-group">
                            <label for="status" class="filter-label">Statut</label>
                            <select id="status" name="status" class="form-input">
                                <option value="" <%= status.isEmpty() ? "selected" : "" %>>Tous (hors brouillons)</option>
                                <option value="PUBLISHED" <%= "PUBLISHED".equals(status) ? "selected" : "" %>>Publiée</option>
                                <option value="TO_VALIDATE" <%= "TO_VALIDATE".equals(status) ? "selected" : "" %>>À valider</option>
                                <option value="REJECTED" <%= "REJECTED".equals(status) ? "selected" : "" %>>Refusée</option>
                                <option value="ARCHIVED" <%= "ARCHIVED".equals(status) ? "selected" : "" %>>Archivée</option>
                            </select>
                        </div>
                        <% } %>

                        <div class="filter-group">
                            <label for="sortBy" class="filter-label">Trier par</label>
                            <div class="sort-pair">
                                <select id="sortBy" name="sortBy" class="form-input">
                                    <option value="DATE" <%= "DATE".equals(sortBy) ? "selected" : "" %>>Date de publication</option>
                                    <option value="VIEWS" <%= "VIEWS".equals(sortBy) ? "selected" : "" %>>Nombre de vues</option>
                                    <option value="TITLE" <%= "TITLE".equals(sortBy) ? "selected" : "" %>>Nom</option>
                                    <option value="AUTHOR" <%= "AUTHOR".equals(sortBy) ? "selected" : "" %>>Auteur</option>
                                </select>

                                <select name="sortDir" aria-label="Ordre de tri" class="form-input">
                                    <option value="DESC" <%= "DESC".equals(sortDir) ? "selected" : "" %>>Décroissant</option>
                                    <option value="ASC" <%= "ASC".equals(sortDir) ? "selected" : "" %>>Croissant</option>
                                </select>
                            </div>
                        </div>
                    </div>

                    <% if (availableTags != null && !availableTags.isEmpty()) { %>
                    <div class="filter-group filter-group--tags">
                        <span class="filter-label">Familles</span>
                        <div class="tags-pills">
                            <% for (Tag tag : availableTags) {
                            boolean checked = selectedTagIds.contains(tag.getId());
                            %>
                            <label class="tag-pill <%= checked ? "is-checked" : "" %>">
                            <input type="checkbox"
                                   name="tagId"
                                   value="<%= tag.getId() %>"
                            <%= checked ? "checked" : "" %>>
                            <span><%= tag.getName() %></span>
                            </label>
                            <% } %>
                        </div>
                    </div>
                    <% } %>
                    </div>
                </form>
            </section>
            <% if (flashMessage != null && !flashMessage.isBlank()) { %>
            <p class="message"><%= flashMessage %></p>
            <% } %>

            <% if (error != null && !error.isBlank()) { %>
            <p class="message message--error" role="alert"><%= error %></p>
            <% } %>

            <% if (recipePage != null) { %>
            <div class="results-toolbar">
                <p class="recipes-count">
                    <strong><%= recipePage.getTotalElements() %></strong> recette(s) trouvée(s)
                </p>
                <% if (!recipePage.isEmpty()) { %>
                <p class="recipes-count">
                    Page <%= recipePage.getCurrentPage() %> sur <%= recipePage.getTotalPages() %>
                </p>
                <% } %>
            </div>

            <% if (recipePage.isEmpty()) { %>
            <div class="empty-state">
                <h2 class="empty-state__title">Aucune recette ne correspond à votre recherche</h2>
                <p class="empty-state__text">
                    Essayez de retirer un ingrédient, d'élargir vos critères ou de réinitialiser les filtres.
                </p>
                <a href="<%= ctx %>/recipes/explore" class="btn">Voir toutes les recettes</a>
            </div>
            <% } else { %>
            <div class="recipe-grid">
                <% for (Recipe recipe : recipePage.getRecipes()) {
                String statusRaw = (recipe.getStatus() != null && recipe.getStatus().getName() != null) ? recipe.getStatus().getName() : "";
                boolean showStatusBadge = !statusRaw.isEmpty();
                %>
                <article class="recipe-card">
                    <a href="<%= ctx %>/recipes/<%= recipe.getId() %>" class="recipe-card__link">
                        <div class="recipe-card__photo">
                            <% if (recipe.getPhoto() != null && recipe.getPhoto().length > 0) {
                            String base64 = Base64.getEncoder().encodeToString(recipe.getPhoto());
                            %>
                            <img src="data:image/jpeg;base64,<%= base64 %>"
                                 alt="<%= recipe.getName() %>"
                                 class="recipe-card__img"
                                 loading="lazy">
                            <% } else { %>
                            <div class="recipe-card__placeholder" aria-hidden="true">
                                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.6"
                                     stroke-linecap="round" stroke-linejoin="round">
                                    <path d="M11 20A7 7 0 0 1 9.8 6.1C15.5 5 17 4.48 19 2c1 2 2 4.18 2 8 0 5.5-4.78 10-10 10Z"/>
                                    <path d="M2 21c0-3 1.85-5.36 5.08-6C9.5 14.52 12 13 13 12"/>
                                </svg>
                            </div>
                            <% } %>

                            <% if (showStatusBadge) { %>
                            <span class="status-badge <%= formatStatusCss(statusRaw) %>">
                                        <%= formatStatusLabel(statusRaw) %>
                                    </span>
                            <% } %>
                        </div>

                        <div class="recipe-card__body">
                            <% if (recipe.getTags() != null && !recipe.getTags().isEmpty()) { %>
                            <ul class="tag-list">
                                <% for (Tag tag : recipe.getTags()) { %>
                                <li class="tag"><%= tag.getName() %></li>
                                <% } %>
                            </ul>
                            <% } %>

                            <h2 class="recipe-card__title"><%= recipe.getName() %></h2>

                            <% if (recipe.getPublicationDate() != null) { %>
                            <p class="recipe-card__date">Publiée le <%= recipe.getPublicationDate() %></p>
                            <% } %>

                            <div class="recipe-card__meta">
                                    <span>
                                        <% if (recipe.getUser() != null) { %>
                                            Par <%= recipe.getUser().getFirstname() %> <%= recipe.getUser().getLastname() %>
                                        <% } else { %>
                                            Auteur inconnu
                                        <% } %>
                                    </span>
                                <span><%= recipe.getViewsCount() %> vue(s)</span>
                            </div>
                        </div>
                    </a>
                </article>
                <% } %>
            </div>

            <% if (recipePage.getTotalPages() > 1) { %>
            <nav class="pagination" aria-label="Pagination des résultats">
                <% if (recipePage.hasPrevious()) { %>
                <button type="submit"
                        form="searchForm"
                        name="page"
                        value="<%= recipePage.getCurrentPage() - 1 %>"
                        class="btn">
                    &larr; Précédent
                </button>
                <% } else { %>
                <span class="btn btn--disabled">&larr; Précédent</span>
                <% } %>

                <span class="pagination__info">
                        <%= recipePage.getCurrentPage() %> / <%= recipePage.getTotalPages() %>
                    </span>

                <% if (recipePage.hasNext()) { %>
                <button type="submit"
                        form="searchForm"
                        name="page"
                        value="<%= recipePage.getCurrentPage() + 1 %>"
                        class="btn">
                    Suivant &rarr;
                </button>
                <% } else { %>
                <span class="btn btn--disabled">Suivant &rarr;</span>
                <% } %>
            </nav>
            <% } %>
            <% } %>
            <% } %>
        </main>

        <jsp:include page="/WEB-INF/views/partials/footer.jsp"/>

        </body>
        </html>