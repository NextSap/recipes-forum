<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%
String ctx = request.getContextPath();

String selectedStatus = (String) request.getAttribute("selectedStatus");
if (selectedStatus == null || selectedStatus.isBlank()) {
  selectedStatus = "PUBLISHED";
}

  String flashMessage = (String) request.getAttribute("flashMessage");
%>
<!DOCTYPE html>
<html lang="fr">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Mes recettes — À table.</title>
  <link rel="preconnect" href="https://fonts.googleapis.com">
  <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
  <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&family=Playfair+Display:wght@700&display=swap"
        rel="stylesheet">
  <link rel="stylesheet" href="<%= ctx %>/styles/app.css">
  <link rel="stylesheet" href="<%= ctx %>/styles/view-all-recipe.css">
  <link rel="stylesheet" href="<%= ctx %>/styles/explore-recipes.css">
  <link rel="stylesheet" href="<%= ctx %>/styles/responsive.css">
</head>
<body>
<jsp:include page="/WEB-INF/views/partials/header.jsp"/>

<main class="container">
  <section class="recipes-head">
    <p class="eyebrow">Espace auteur</p>
    <h1 class="page-title">Mes recettes</h1>
    <p class="explore-subtitle">Retrouvez vos recettes publiées, vos brouillons, ainsi que vos recettes en attente, refusées ou archivées.</p>
  </section>

  <% if (flashMessage != null && !flashMessage.isBlank()) { %>
  <p class="message"><%= flashMessage %>
  </p>
  <% } %>

  <div class="status-filter-bar">
    <form method="get" action="<%= ctx %>/recipes/mine" class="status-filter-bar__control">
      <label for="status" class="filter-label">Statut</label>
      <select id="status" name="status" class="form-input" onchange="this.form.submit()">
        <option value="PUBLISHED" <%= "PUBLISHED".equals(selectedStatus) ? "selected" : "" %>>Publiées</option>
        <option value="DRAFT" <%= "DRAFT".equals(selectedStatus) ? "selected" : "" %>>Brouillons</option>
        <option value="TO_VALIDATE" <%= "TO_VALIDATE".equals(selectedStatus) ? "selected" : "" %>>À valider</option>
        <option value="REJECTED" <%= "REJECTED".equals(selectedStatus) ? "selected" : "" %>>Refusées</option>
        <option value="ARCHIVED" <%= "ARCHIVED".equals(selectedStatus) ? "selected" : "" %>>Archivées</option>
      </select>
    </form>

    <a href="<%= ctx %>/recipes/create" class="btn-primary">+ Créer une recette</a>
  </div>

  <jsp:include page="/WEB-INF/views/partials/recipes-grid.jsp"/>
</main>

<jsp:include page="/WEB-INF/views/partials/footer.jsp"/>
</body>
</html>