<%@ page import="be.lesdalton.models.User" %>
<%@ page import="be.lesdalton.models.Modo" %>
<%@ page import="be.lesdalton.models.Admin" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%
    String ctx = request.getContextPath();
    Object currentUserObj = (session != null) ? session.getAttribute("currentUser") : null;
    User currentUser = (currentUserObj instanceof User) ? (User) currentUserObj : null;

    boolean isAuthenticated = (currentUser != null) || Boolean.TRUE.equals(request.getAttribute("isAuthenticated"));
    boolean isAdmin = (currentUser instanceof Admin) || Boolean.TRUE.equals(request.getAttribute("isAdmin"));
    boolean canModerate = (currentUser instanceof Modo) || isAdmin || Boolean.TRUE.equals(request.getAttribute("canModerate"));
%>
<header class="site-header">
    <div class="site-header__inner">
        <a class="site-logo" href="<%= ctx %>/recipes">À table.</a>

        <nav class="site-nav" aria-label="Navigation principale">
            <a class="site-nav__link site-nav__link--active" href="<%= ctx %>/recipes/explore">Explorer</a>
            <a class="site-nav__link" href="<%= ctx %>/recipes/create">Créer une recette</a>

            <% if (isAuthenticated) { %>
            <a class="site-nav__link" href="<%= ctx %>/recipes/mine">Mes recettes</a>
            <% } %>

            <% if (canModerate) { %>
            <a class="site-nav__link" href="<%= ctx %>/modo/recipes">Modération</a>
            <% } %>

            <% if (isAuthenticated) { %>
            <a class="site-nav__link" href="<%= ctx %>/logout">Déconnexion</a>
            <% } else { %>
            <a class="site-nav__link" href="<%= ctx %>/login">Connexion</a>
            <% } %>
        </nav>
    </div>
</header>