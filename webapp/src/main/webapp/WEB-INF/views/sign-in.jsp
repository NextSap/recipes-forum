<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page errorPage="" %>

<%
    Object errorObject = request.getAttribute("errorMessage");
    if (errorObject == null) {
        errorObject = request.getAttribute("error");
    }
    String errorMessage = errorObject != null ? errorObject.toString() : "";

    Object loginValueObject = request.getAttribute("loginValue");
    if (loginValueObject == null) {
        loginValueObject = request.getAttribute("email");
    }
    String loginValue = loginValueObject != null ? loginValueObject.toString() : "";

    Object firstnameObject = request.getAttribute("firstname");
    String firstnameValue = firstnameObject != null ? firstnameObject.toString() : "";

    Object lastnameObject = request.getAttribute("lastname");
    String lastnameValue = lastnameObject != null ? lastnameObject.toString() : "";

    String contextPath = request.getContextPath();
%>

<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Inscription — À table.</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&family=Playfair+Display:wght@700&display=swap"
          rel="stylesheet">

    <link rel="stylesheet" href="<%= contextPath %>/styles/create-recipe.css">
    <link rel="stylesheet" href="<%= contextPath %>/styles/connexion.css">
</head>
<body class="login-page">

<header class="site-header">
    <a href="<%= contextPath %>/" class="brand-logo">
        <span class="brand-icon" aria-hidden="true">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
                <path d="M11 20A7 7 0 0 1 9.8 6.1C15.5 5 17 4.48 19 2c1 2 2 4.18 2 8 0 5.5-4.78 10-10 10Z"/>
                <path d="M2 21c0-3 1.85-5.36 5.08-6C9.5 14.52 12 13 13 12"/>
            </svg>
        </span>
        <span>À table<span class="brand-dot">.</span></span>
    </a>

    <nav class="header-nav" aria-label="Navigation principale">
        <a href="<%= contextPath %>/recipes/create" class="nav-link">Explorer</a> <!-- later it will be the welcoming page-->
        <a href="<%= contextPath %>/login" class="nav-pill">
            <span class="nav-pill-arrow" aria-hidden="true">&#8599;</span>
            <span>Recettes</span>
        </a>
    </nav>
</header>

<main class="login-layout">
    <section class="sage-panel" aria-label="Présentation">
        <div class="sage-leaf" aria-hidden="true">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round">
                <path d="M11 20A7 7 0 0 1 9.8 6.1C15.5 5 17 4.48 19 2c1 2 2 4.18 2 8 0 5.5-4.78 10-10 10Z"/>
                <path d="M2 21c0-3 1.85-5.36 5.08-6C9.5 14.52 12 13 13 12"/>
            </svg>
        </div>
        <p class="sage-kicker">Rejoignez la tablée</p>
        <h1 class="sage-title">Les bonnes choses se partagent.</h1>
        <p class="sage-subtitle">
            Créez vos recettes, transmettez vos secrets et laissez-vous inspirer.
        </p>
    </section>

    <section class="form-card login-card" aria-label="Formulaire d'inscription">
        <div class="auth-tabs" role="tablist">
            <a href="<%= contextPath %>/login" class="auth-tab" role="tab" aria-selected="false">Connexion</a>
            <a href="<%= contextPath %>/sign-in" class="auth-tab is-active" role="tab" aria-selected="true">Inscription</a>
        </div>

        <h2 class="login-heading">Créez votre compte</h2>

        <form id="registerForm" action="<%= contextPath %>/sign-in" method="post" novalidate>
            <div class="form-group">
                <label for="firstname" class="form-label">Prénom *</label>
                <input type="text" id="firstname" name="firstname"
                       value="<%= firstnameValue %>"
                       placeholder="Clara" required>
            </div>

            <div class="form-group">
                <label for="lastname" class="form-label">Nom *</label>
                <input type="text" id="lastname" name="lastname"
                       value="<%= lastnameValue %>"
                       placeholder="Martin" required>
            </div>

            <div class="form-group">
                <label for="email" class="form-label">Email *</label>
                <input type="email" id="email" name="email"
                       value="<%= loginValue %>"
                       placeholder="clara.martin@exemple.be" required>
                <p class="field-hint">3 à 30 caractères ou adresse e-mail de votre compte.</p>
            </div>

            <div class="form-group">
                <label for="password" class="form-label">Mot de passe *</label>
                <input type="password" id="password" name="password"
                       placeholder="••••••••" required>
                <p class="field-hint">10 caractères minimum. Les nouveaux comptes ont le rôle utilisateur.</p>
            </div>

            <div class="form-actions">
                <button type="submit" class="btn-primary login-submit">Créer mon compte</button>
                <p id="formErrorBox" class="error-banner"
                   style="display: <%= errorMessage.isEmpty() ? "none" : "block" %>;"><%= errorMessage %></p>
            </div>
        </form>
    </section>
</main>

</body>
</html>