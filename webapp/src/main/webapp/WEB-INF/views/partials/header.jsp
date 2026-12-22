<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%
    String ctx = request.getContextPath();
    boolean isAuthenticated = Boolean.TRUE.equals(request.getAttribute("isAuthenticated"));
    boolean canModerate = Boolean.TRUE.equals(request.getAttribute("canModerate"));
    boolean isAdmin = Boolean.TRUE.equals(request.getAttribute("isAdmin"));
%>
<header class="site-header">
    <div class="site-header__inner">
        <a class="site-logo" href="<%= ctx %>/recipes">À table.</a>

        <nav class="site-nav" aria-label="Navigation principale">
            <a class="site-nav__link site-nav__link--active" href="<%= ctx %>/recipes/explore">Explorer</a>
            <a class="site-nav__link" href="<%= ctx %>/recipes/create">Créer une recette</a>

            <% if (canModerate || isAdmin) { %>
            <a class="site-nav__link" href="<%= ctx %>/hello-servlet">Modération</a>
            <% } %>

            <% if (isAuthenticated) { %>
            <a class="site-nav__link" href="<%= ctx %>/logout">Déconnexion</a>
            <% } else { %>
            <a class="site-nav__link" href="<%= ctx %>/login">Connexion</a>
            <% } %>
        </nav>
    </div>
</header>