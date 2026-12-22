<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%
    String ctx = request.getContextPath();
%>
<header class="site-header">
    <div class="site-header__inner">
        <a class="site-logo" href="<%= ctx %>/recipes">À table.</a>

        <nav class="site-nav" aria-label="Navigation principale">
            <a class="site-nav__link site-nav__link--active" href="<%= ctx %>/recipes/explore">Explorer</a>
            <a class="site-nav__link" href="<%= ctx %>/recipes/create">Créer une recette</a>
            <a class="site-nav__link" href="<%= ctx %>/login">Connexion</a>
            <%-- TODO : "Mes recettes", "Modération" et le compte connecté quand ces pages existeront --%>
        </nav>
    </div>
</header>