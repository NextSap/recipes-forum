<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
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
    <title>Recettes</title>
</head>
<body>
<h1>Recettes</h1>

<% if (error != null) { %>
    <p class="error"><%= error %></p>
<% } else if (recipePage == null || recipePage.getRecipes().isEmpty()) { %>
    <p>Aucune recette publiée pour le moment.</p>
<% } else { %>
    <div class="recipe-grid">
        <% for (RecipeCardDto recipe : recipePage.getRecipes()) { %>
            <article class="recipe-card">
                <h2><%= recipe.getName() %></h2>
                <p>Par <%= recipe.getAuthor() %> · <%= recipe.getPublicationDate() %> · <%= recipe.getViewsCount() %> vues</p>
                <ul class="tags">
                    <% for (String tag : recipe.getTags()) { %>
                        <li><%= tag %></li>
                    <% } %>
                </ul>
            </article>
        <% } %>
    </div>

    <nav class="pagination">
        <% if (recipePage.getPage() > 1) { %>
            <a href="<%= contextPath %>/recipes?page=<%= recipePage.getPage() - 1 %>&size=<%= recipePage.getSize() %>">Précédent</a>
        <% } %>
        <span>Page <%= recipePage.getPage() %></span>
        <% if (recipePage.getPage() * recipePage.getSize() < recipePage.getTotal()) { %>
            <a href="<%= contextPath %>/recipes?page=<%= recipePage.getPage() + 1 %>&size=<%= recipePage.getSize() %>">Suivant</a>
        <% } %>
    </nav>
<% } %>
</body>
</html>