<%@ page contentType="text/html; charset=UTF-8" isErrorPage="true" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Méthode non autorisée (405)</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/styles/error.css">
</head>
<body>
<main>
    <h1>Méthode non autorisée</h1>
    <p>Cette action n'est pas autorisée pour cette adresse.</p>
    <p>
        <a href="<%= request.getContextPath() %>/recipes">Retour à l'accueil</a>
        <% if (request.getSession(false) == null || request.getSession(false).getAttribute("currentUser") == null) { %>
        | <a href="<%= request.getContextPath() %>/login">Se connecter</a>
        <% } %>
    </p>
</main>
</body>
</html>