<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="be.lesdalton.models.Recipe" %>
<%@ page import="be.lesdalton.models.RecipeProduct" %>
<%@ page import="be.lesdalton.models.Step" %>
<%@ page import="be.lesdalton.models.Tag" %>
<%@ page import="be.lesdalton.models.User" %>
<%@ page import="java.text.DecimalFormat" %>
<%@ page import="java.text.SimpleDateFormat" %>
<%@ page import="be.lesdalton.webapp.utils.HtmlUtils" %>

<%
    Recipe recipe = (Recipe) request.getAttribute("recipe");
    User currentUser = (User) session.getAttribute("currentUser");
    String contextPath = request.getContextPath();
    boolean published = "PUBLISHED".equals(recipe.getStatus().getName());
    boolean isModo = session.getAttribute("currentUser") instanceof User user && user.isAuthorized("MODO");
    SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
    DecimalFormat quantityFormat = new DecimalFormat("0.##");
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><%= HtmlUtils.escape(recipe.getName()) %> - À table</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600&family=Playfair+Display:wght@700&display=swap"
          rel="stylesheet">
    <link rel="stylesheet" href="<%= contextPath %>/styles/app.css">
    <link rel="stylesheet" href="<%= contextPath %>/styles/responsive.css">
    <link rel="stylesheet" href="<%= contextPath %>/styles/view-recipe.css">
</head>
<body>
<jsp:include page="/WEB-INF/views/partials/header.jsp"/>

<main class="container recipe-page">
    <a class="back-link" href="<%= contextPath %>/recipes">← Retour aux recettes</a>

    <section class="recipe-hero">
        <% if (recipe.getPhoto() != null) { %>
            <img class="recipe-hero__photo" src="data:image/jpeg;base64,<%= recipe.photoBase64() %>" alt="">
        <% } else { %>
            <img class="recipe-hero__photo" src="<%= contextPath %>/images/default-recipe.jpg" alt="">
        <% } %>

        <div class="recipe-hero__body">
            <% if (published) { %>
                <span class="recipe-status recipe-status--published">Publiée</span>
            <% } else { %>
                <span class="recipe-status">Non publiée</span>
            <% } %>

            <h1 class="recipe-hero__title"><%= HtmlUtils.escape(recipe.getName()) %></h1>

            <p class="recipe-hero__description"><%= HtmlUtils.escape(recipe.getDescription()) %></p>

            <div class="recipe-hero__meta">
                <p class="recipe-hero__author">
                    Par <strong><%= HtmlUtils.escape(recipe.getUser().getFirstname()) %> <%= HtmlUtils.escape(recipe.getUser().getLastname()) %></strong>
                </p>
                <p>
                    <% if (recipe.getPublicationDate() != null) { %>
                        <%= dateFormat.format(recipe.getPublicationDate()) %> ·
                    <% } %>
                    <%= recipe.getViewsCount() %> vue(s)
                </p>
            </div>

            <% if (recipe.getTags() != null && !recipe.getTags().isEmpty()) { %>
                <ul class="recipe-tags">
                    <% for (Tag tag : recipe.getTags()) { %>
                        <li class="recipe-tags__item"><%= HtmlUtils.escape(tag.getName()) %></li>
                    <% } %>
                </ul>
            <% } %>

            <% if (isModo && !"ARCHIVED".equals(recipe.getStatus().getName())) { %>
                <form action="<%= contextPath %>/modo/archive" method="post"
                      onsubmit="return confirm('Archiver cette recette ? Cette action est définitive.');">
                    <input type="hidden" name="id" value="<%= recipe.getId() %>">
                    <button type="submit" class="btn btn--archive">Archiver la recette</button>
                </form>
            <% } %>
            <% if (recipe.isMine(currentUser) && recipe.getStatus().getName().equals("DRAFT")) { %>
            <form action="<%= contextPath %>/recipes/askValidation" method="post">
                <input type="hidden" name="id" value="<%= recipe.getId() %>">
                <button type="submit" class="btn btn--archive">Demander la validation d'un modérateur</button>
            </form>
            <% } %>
            <% if (recipe.isMine(currentUser)) { %>
            <form action="<%= contextPath %>/recipes/delete" method="post">
                <input type="hidden" name="id" value="<%= recipe.getId() %>">
                <button type="submit" class="btn btn--archive">Supprimer la recette</button>
            </form>
            <% } %>
            <% if (recipe.isMine(currentUser)) { %>
                <form action="<%= contextPath %>/recipes/edit" method="get">
                    <input type="hidden" name="id" value="<%= recipe.getId() %>">
                    <button type="submit" class="btn btn--archive">Modifier la recette</button>
                </form>
            <% } %>
        </div>
    </section>

    <div class="recipe-content">
        <section class="ingredients">
            <h2 class="recipe-section__title">Ingrédients</h2>
            <% if (recipe.getRecipeProducts() == null || recipe.getRecipeProducts().isEmpty()) { %>
                <p class="recipe-section__empty">Aucun ingrédient renseigné.</p>
            <% } else { %>
                <ul class="ingredients__list">
                    <% for (RecipeProduct rp : recipe.getRecipeProducts()) { %>
                        <li class="ingredients__item">
                            <label class="ingredients__label">
                                <input type="checkbox">
                                <span>
                                    <%= quantityFormat.format(rp.getQuantity()) %>
                                    <%= HtmlUtils.escape(rp.getStockUnit().getUnitReference()) %>
                                    de <%= HtmlUtils.escape(rp.getProduct().getName().toLowerCase()) %>
                                </span>
                            </label>
                        </li>
                    <% } %>
                </ul>
            <% } %>
        </section>

        <section class="steps">
            <h2 class="recipe-section__title">À vos fourneaux</h2>
            <% if (recipe.getSteps() == null || recipe.getSteps().isEmpty()) { %>
                <p class="recipe-section__empty">Aucune étape renseignée.</p>
            <% } else { %>
                <ol class="steps__list">
                    <% for (Step step : recipe.getSteps()) { %>
                        <li class="steps__item">
                            <span class="steps__number"><%= String.format("%02d", step.getOrderNumber()) %></span>
                            <p class="steps__text"><%= HtmlUtils.escape(step.getInstruction()) %></p>
                        </li>
                    <% } %>
                </ol>
            <% } %>
        </section>
    </div>
</main>

<jsp:include page="/WEB-INF/views/partials/footer.jsp"/>
</body>
</html>