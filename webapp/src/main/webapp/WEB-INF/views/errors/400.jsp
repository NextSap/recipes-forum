<%@ page contentType="text/html; charset=UTF-8" isErrorPage="true" %>
<%@ page import="jakarta.servlet.RequestDispatcher" %>
<%
    String ctx = request.getContextPath();
    Object errorMsgAttr = request.getAttribute(RequestDispatcher.ERROR_MESSAGE);
    String message = (errorMsgAttr != null && !errorMsgAttr.toString().isBlank())
            ? errorMsgAttr.toString()
            : (exception != null && exception.getMessage() != null && !exception.getMessage().isBlank())
            ? exception.getMessage()
            : "La requête est invalide ou incomplète.";

    HttpSession currentSession = request.getSession(false);
    boolean isLoggedIn = currentSession != null && currentSession.getAttribute("currentUser") != null;
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Requête invalide (400)</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600&family=Playfair+Display:wght@700&display=swap"
          rel="stylesheet">
    <link rel="stylesheet" href="<%= ctx %>/styles/error.css">
</head>
<body>
<main>
    <h1>Requête invalide</h1>
    <p><%= message %></p>
    <p>
        <a href="<%= ctx %>/recipes">Retour à l'accueil</a>
        <% if (!isLoggedIn) { %>
        | <a href="<%= ctx %>/login">Se connecter</a>
        <% } %>
    </p>
</main>
</body>
</html>