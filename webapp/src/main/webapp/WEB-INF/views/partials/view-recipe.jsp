<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="be.lesdalton.models.Recipe" %>
<%@ page import="be.lesdalton.models.RecipeProduct" %>
<%@ page import="be.lesdalton.models.Step" %>
<%@ page import="be.lesdalton.models.Tag" %>
<%@ page import="java.text.DecimalFormat" %>
<%@ page import="java.text.SimpleDateFormat" %>
<%@ page import="be.lesdalton.webapp.utils.HtmlUtils" %>

<%
    Recipe recipe = (Recipe) request.getAttribute("recipe");
    String contextPath = request.getContextPath();
    boolean published = "PUBLISHED".equals(recipe.getStatus().getName());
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
        <%-- TODO 1 : si recipe.getPhoto() n'est pas null, src="data:image/jpeg;base64,<photoBase64()>" --%>
        <img class="recipe-hero__photo" src="<%= contextPath %>/images/default-recipe.jpg" alt="">

        <div class="recipe-hero__body">
            <% if (published) { %>
                <span class="recipe-status recipe-status--published">Publiée</span>
            <% } else { %>
                <span class="recipe-status">Non publiée</span>
            <% } %>

            <h1 class="recipe-hero__title"><%= HtmlUtils.escape(recipe.getName()) %></h1>

            <%-- TODO 2 : la description, échappée --%>
            <p class="recipe-hero__description"></p>

            <div class="recipe-hero__meta">
                <%-- TODO 3 : prénom et nom de l'auteur, échappés --%>
                <p class="recipe-hero__author">Par <strong></strong></p>
                <%-- TODO 4 : la date (null si pas publiée !) avec dateFormat.format(...), et le nombre de vues --%>
                <p></p>
            </div>

            <%-- TODO 5 : une <li> par tag, seulement s'il y a des tags --%>
            <ul class="recipe-tags">
                <li class="recipe-tags__item"></li>
            </ul>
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
            <%-- TODO 6 : même principe que les ingrédients, avec recipe.getSteps().
                 Numéro sur 2 chiffres : String.format("%02d", step.getOrderNumber()) --%>
            <ol class="steps__list">
                <li class="steps__item">
                    <span class="steps__number"></span>
                    <p class="steps__text"></p>
                </li>
            </ol>
        </section>
    </div>
</main>

<jsp:include page="/WEB-INF/views/partials/footer.jsp"/>
</body>
</html>
