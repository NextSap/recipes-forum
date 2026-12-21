<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="be.lesdalton.dto.RecipePageDto" %>
<%@ page import="be.lesdalton.dto.RecipeCardDto" %>

<%
    RecipePageDto recipePage = (RecipePageDto) request.getAttribute("recipePage");
    String error = (String) request.getAttribute("error");
    String contextPath = request.getContextPath();
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Recettes - À table</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600&family=Playfair+Display:wght@700&display=swap"
          rel="stylesheet">
    <%-- Ordre important : commun, spécifique à la page, puis responsive en dernier --%>
    <link rel="stylesheet" href="<%= contextPath %>/styles/app.css">
    <link rel="stylesheet" href="<%= contextPath %>/styles/view-all-recipe.css">
    <link rel="stylesheet" href="<%= contextPath %>/styles/responsive.css">
</head>
<body>
<jsp:include page="/WEB-INF/views/partials/header.jsp"/>

<main class="container">
    <section class="recipes-head">
        <p class="eyebrow">À découvrir</p>
        <h1 class="page-title">Les recettes du moment</h1>
        <% if (recipePage != null) { %>
            <p class="recipes-count"><%= recipePage.getTotal() %> recette(s)</p>
        <% } %>
    </section>

    <% if (error != null) { %>
        <p class="message message--error"><%= error %></p>
    <% } else if (recipePage == null || recipePage.getRecipes().isEmpty()) { %>
        <p class="message">Aucune recette publiée pour le moment.</p>
    <% } else { %>
        <div class="recipe-grid">
            <% for (RecipeCardDto recipe : recipePage.getRecipes()) { %>
                <article class="recipe-card" data-id="<%= recipe.getId() %>">
                    <%-- TODO : photo via l'endpoint dédié --%>
                    <div class="recipe-card__photo" aria-hidden="true"></div>
                    <div class="recipe-card__body">
                        <% if (recipe.getTags() != null && !recipe.getTags().isEmpty()) { %>
                            <ul class="tag-list">
                                <% for (String tag : recipe.getTags()) { %>
                                    <li class="tag"><%= tag %></li>
                                <% } %>
                            </ul>
                        <% } %>
                        <h2 class="recipe-card__title">
                            <a href="<%= contextPath %>/recipe?id=<%= recipe.getId() %>"><%= recipe.getName() %></a>
                        </h2>
                        <div class="recipe-card__meta">
                            <span>Par <%= recipe.getAuthor() %></span>
                            <span><%= recipe.getViewsCount() %> vues</span>
                        </div>
                    </div>
                </article>
            <% } %>
        </div>

        <nav class="recipePage" aria-label="Pagination">
            <% if (recipePage.getPage() > 1) { %>
                <a class="btn" href="<%= contextPath %>/recipes?page=<%= recipePage.getPage() - 1 %>&size=<%= recipePage.getSize() %>">Précédent</a>
            <% } else { %>
                <span class="btn btn--disabled">Précédent</span>
            <% } %>

            <span class="pagination__info"><%= recipePage.getPage() %> / <%= recipePage.getTotalPages() %></span>

            <% if (recipePage.getPage() < recipePage.getTotalPages()) { %>
                <a class="btn" href="<%= contextPath %>/recipes?page=<%= recipePage.getPage() + 1 %>&size=<%= recipePage.getSize() %>">Suivant</a>
            <% } else { %>
                <span class="btn btn--disabled">Suivant</span>
            <% } %>
        </nav>
    <% } %>
</main>

<jsp:include page="/WEB-INF/views/partials/footer.jsp"/>
</body>
</html>
