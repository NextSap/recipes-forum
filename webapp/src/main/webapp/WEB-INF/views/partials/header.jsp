<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="be.lesdalton.models.User" %>
<%
String ctx = request.getContextPath();
String activeNav = (String) request.getAttribute("activeNav");

Object rawUser = (session != null) ? session.getAttribute("currentUser") : null;
User currentUser = (rawUser instanceof User) ? (User) rawUser : null;

String displayName = "Mon profil";
String initials = "U";

if (currentUser != null) {
    String firstname = currentUser.getFirstname() != null ? currentUser.getFirstname().trim() : "";
    String lastname = currentUser.getLastname() != null ? currentUser.getLastname().trim() : "";
    String fullName = (firstname + " " + lastname).trim();

    if (!fullName.isEmpty()) {
        displayName = fullName;
    }

    StringBuilder sb = new StringBuilder();
    if (!firstname.isEmpty()) {
        sb.append(Character.toUpperCase(firstname.charAt(0)));
    }
    if (!lastname.isEmpty()) {
        sb.append(Character.toUpperCase(lastname.charAt(0)));
    }
    if (sb.length() > 0) {
        initials = sb.toString();
    }
}
%>
<header class="site-header">
    <div class="site-header__inner">
        <a class="site-logo" href="<%= ctx %>/recipes/home">À table.</a>

        <nav class="site-nav" aria-label="Navigation principale">
            <a class="site-nav__link <%= "explore".equals(activeNav) ? "site-nav__link--active" : "" %>"
            href="<%= ctx %>/recipes/explore">Explorer</a>
            <a class="site-nav__link <%= "mine".equals(activeNav) ? "site-nav__link--active" : "" %>"
            href="<%= ctx %>/recipes/mine">Mes recettes</a>

            <% if (currentUser == null) { %>
            <a class="btn-primary site-nav__cta"
               href="<%= ctx %>/login">Se connecter</a>
            <% } else { %>
            <details class="nav-profile">
                <summary class="nav-profile__trigger <%= "profile".equals(activeNav) ? "is-active" : "" %>"
                aria-label="Menu du compte">
                <span class="nav-profile__avatar" aria-hidden="true"><%= initials %></span>
                <span class="nav-profile__name"><%= displayName %></span>
                <svg class="nav-profile__chevron" viewBox="0 0 24 24" width="16" height="16"
                     fill="none" stroke="currentColor" stroke-width="2"
                     stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                    <path d="m6 9 6 6 6-6"/>
                </svg>
                </summary>

                <div class="nav-profile__menu" role="menu">
                    <a href="<%= ctx %>/profile" class="nav-profile__item" role="menuitem">
                        Mon profil
                    </a>
                    <div class="nav-profile__divider" aria-hidden="true"></div>
                    <form action="<%= ctx %>/logout" method="post" class="nav-profile__form">
                        <button type="submit" class="nav-profile__item nav-profile__item--danger" role="menuitem">
                            Se déconnecter
                        </button>
                    </form>
                </div>
            </details>
            <% } %>
        </nav>
    </div>
</header>
<script src="<%= ctx %>/js/header.js" defer></script>