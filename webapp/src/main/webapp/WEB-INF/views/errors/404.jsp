<%@ page contentType="text/html; charset=UTF-8" isErrorPage="true" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Page introuvable (404)</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/styles/error.css">
</head>
<body>
<main>
    <h1>Page introuvable</h1>
    <p>La page ou la ressource demandée n'existe pas ou a été déplacée.</p>
    <p>
        <a href="<%= request.getContextPath() %>/recipes">Retour à l'accueil</a>
        <% if (request.getSession(false) == null || request.getSession(false).getAttribute("currentUser") == null) { %>
        | <a href="<%= request.getContextPath() %>/login">Se connecter</a>
        <% } %>
    </p>
</main>
</body>
</html>