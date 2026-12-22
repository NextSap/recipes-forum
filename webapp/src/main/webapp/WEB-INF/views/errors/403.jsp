<%@ page contentType="text/html; charset=UTF-8" isErrorPage="true" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Accès refusé (403)</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/src/main/webapp/styles/error.css">
</head>
<body>
<main>
    <h1>Accès refusé</h1>
    <p>Ton compte n'a pas les droits nécessaires pour consulter cette page.</p>
    <p>
        <a href="<%= request.getContextPath() %>/recipes">Retour à l'accueil</a>
        <% if (request.getSession(false) == null || request.getSession(false).getAttribute("currentUser") == null) { %>
        | <a href="<%= request.getContextPath() %>/login">Se connecter</a>
        <% } %>
    </p>
</main>
</body>
</html>