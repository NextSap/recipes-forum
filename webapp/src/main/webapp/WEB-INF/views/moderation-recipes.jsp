<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="be.lesdalton.models.Recipe" %>
<%@ page import="be.lesdalton.models.RecipePage" %>
<%@ page import="be.lesdalton.models.Tag" %>
<%@ page import="java.net.URLEncoder" %>
<%@ page import="java.nio.charset.StandardCharsets" %>
<%@ page import="java.text.SimpleDateFormat" %>
<%@ page import="java.util.Base64" %>
<%@ page import="java.util.Map" %>

<%!
private String escapeHtml(String value) {
if (value == null) return "";
return value
.replace("&", "&amp;")
.replace("<", "&lt;")
.replace(">", "&gt;")
.replace("\"", "&quot;")
.replace("'", "&#x27;");
}

private String buildPageUrl(String baseUrl, Map<String, String[]> params, int targetPage) {
StringBuilder sb = new StringBuilder(baseUrl).append('?');
if (params != null) {
for (Map.Entry<String, String[]> entry : params.entrySet()) {
String key = entry.getKey();
if ("page".equals(key) || entry.getValue() == null) continue;
for (String value : entry.getValue()) {
if (value != null && !value.isBlank()) {
sb.append(URLEncoder.encode(key, StandardCharsets.UTF_8))
.append('=')
.append(URLEncoder.encode(value.trim(), StandardCharsets.UTF_8))
.append('&');
}
}
}
}
return sb.append("page=").append(targetPage).toString();
}
%>

<%
String ctx = request.getContextPath();
request.setAttribute("activeNav", "moderation");

String selectedStatus = (String) request.getAttribute("selectedStatus");
if (selectedStatus == null || selectedStatus.isBlank()) {
selectedStatus = "TO_VALIDATE";
}
boolean isPendingView = "TO_VALIDATE".equals(selectedStatus);

RecipePage recipePage = (RecipePage) request.getAttribute("recipePage");
String error = (String) request.getAttribute("error");
String successMessage = (String) request.getAttribute("successMessage");
String basePath = ctx + "/recipes/moderation";
SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
%>
<!DOCTYPE html>
<html lang="fr">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Modération — À table.</title>
  <link rel="preconnect" href="https://fonts.googleapis.com">
  <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
  <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&family=Playfair+Display:wght@700&display=swap"
        rel="stylesheet">
  <link rel="stylesheet" href="<%= ctx %>/styles/app.css">
  <link rel="stylesheet" href="<%= ctx %>/styles/view-all-recipe.css">
  <link rel="stylesheet" href="<%= ctx %>/styles/explore-recipes.css">
  <link rel="stylesheet" href="<%= ctx %>/styles/moderation.css">
  <link rel="stylesheet" href="<%= ctx %>/styles/responsive.css">
  <% if (isPendingView) { %>
  <script src="<%= ctx %>/js/moderation-recipes.js" defer></script>
  <% } %>
</head>
<body>
<jsp:include page="/WEB-INF/views/partials/header.jsp"/>

<main class="container">
  <section class="recipes-head">
    <span class="eyebrow">Administration</span>
    <h1 class="page-title">Modération</h1>
    <p class="explore-subtitle">
      Traitez les recettes en attente de validation par lot ou parcourez les recettes refusées et archivées.
    </p>
  </section>

  <form method="get" action="<%= basePath %>" class="status-filter-bar">
    <div class="status-filter-bar__control">
      <label for="status" class="filter-label">Afficher</label>
      <select id="status" name="status" class="form-input" onchange="this.form.submit()">
        <option value="TO_VALIDATE" <%= "TO_VALIDATE".equals(selectedStatus) ? "selected" : "" %>>À valider</option>
        <option value="REJECTED" <%= "REJECTED".equals(selectedStatus) ? "selected" : "" %>>Refusées</option>
        <option value="ARCHIVED" <%= "ARCHIVED".equals(selectedStatus) ? "selected" : "" %>>Archivées</option>
      </select>
      <noscript>
        <button type="submit" class="btn-primary">Afficher</button>
      </noscript>
    </div>

    <% if (recipePage != null) { %>
    <p class="recipes-count">
      <strong><%= recipePage.getTotalElements() %></strong> recette(s)
    </p>
    <% } %>
  </form>

  <% if (successMessage != null && !successMessage.isBlank()) { %>
  <p class="message message--success" role="status"><%= escapeHtml(successMessage) %></p>
  <% } %>

  <% if (!isPendingView) { %>
  <jsp:include page="/WEB-INF/views/partials/recipes-grid.jsp"/>
  <% } else { %>
  <% if (error != null && !error.isBlank()) { %>
  <p class="message message--error" role="alert"><%= escapeHtml(error) %></p>
  <% } %>

  <% if (recipePage != null) { %>
  <% if (recipePage.isEmpty()) { %>
  <div class="empty-state">
    <h2 class="empty-state__title">File de modération vide</h2>
    <p class="empty-state__text">Aucune recette en attente de validation pour le moment.</p>
  </div>
  <% } else { %>
  <form id="batchModerationForm" method="post" action="<%= basePath %>">
    <input type="hidden" id="batchActionInput" name="action" value="">

    <div class="mod-toolbar">
      <label class="mod-select-all">
        <input type="checkbox" id="selectAllRecipes">
        <span>Tout sélectionner</span>
      </label>

      <div class="mod-batch-actions">
        <button type="button" id="btnPublishSelected" class="btn-primary" disabled>
          Publier la sélection (<span id="selectedCount">0</span>)
        </button>
        <button type="button" id="btnRejectSelected" class="btn-danger-outline" disabled>
          Rejeter la sélection
        </button>
      </div>
    </div>

    <div id="rejectPanel" class="reject-panel" hidden>
      <label for="rejectReason" class="filter-label">
        Motif du refus (appliqué à la sélection)
      </label>
      <div class="reject-panel__row">
        <input type="text"
               id="rejectReason"
               name="reason"
               class="form-input"
               placeholder="Ex : Liste d'ingrédients incomplète ou étapes peu claires...">
        <button type="button" id="btnConfirmReject" class="btn-danger">Confirmer le refus</button>
        <button type="button" id="btnCancelReject" class="btn">Annuler</button>
      </div>
      <p id="rejectError" class="recipes-count" style="color: var(--danger); margin-top: 8px;" hidden>
        Veuillez saisir un motif avant de rejeter la sélection.
      </p>
    </div>

    <div class="mod-list">
      <% for (Recipe recipe : recipePage.getRecipes()) {
      byte[] photoBytes = recipe.getPhoto();
      String photoBase64 = (photoBytes != null && photoBytes.length > 0)
      ? Base64.getEncoder().encodeToString(photoBytes)
      : null;
      String authorName = "Auteur inconnu";
      if (recipe.getUser() != null) {
      String fn = recipe.getUser().getFirstname() != null ? recipe.getUser().getFirstname() : "";
      String ln = recipe.getUser().getLastname() != null ? recipe.getUser().getLastname() : "";
      String full = (fn + " " + ln).trim();
      if (!full.isEmpty()) authorName = full;
      }
      String detailUrl = ctx + "/recipes?id=" + recipe.getId();
      %>
      <article class="mod-row">
        <div class="mod-row__check">
          <input type="checkbox"
                 class="recipe-checkbox"
                 name="selectedIds"
                 value="<%= recipe.getId() %>"
                 aria-label="Sélectionner <%= escapeHtml(recipe.getName()) %>">
        </div>

        <div class="mod-row__media">
          <% if (photoBase64 != null) { %>
          <img src="data:image/jpeg;base64,<%= photoBase64 %>"
               alt="<%= escapeHtml(recipe.getName()) %>"
               class="mod-row__img"
               loading="lazy">
          <% } else { %>
          <div class="mod-row__placeholder" aria-hidden="true">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.6"
                 stroke-linecap="round" stroke-linejoin="round">
              <rect x="3" y="4" width="18" height="16" rx="2"/>
              <circle cx="8.5" cy="9.5" r="1.5"/>
              <path d="M21 15l-5-5L5 20"/>
            </svg>
          </div>
          <% } %>
        </div>

        <div class="mod-row__info">
          <div class="mod-row__badges">
            <span class="mod-status-pill">À valider</span>
            <% if (recipe.getTags() != null) {
            for (Tag tag : recipe.getTags()) { %>
            <span class="tag"><%= escapeHtml(tag.getName()) %></span>
            <%  }
            } %>
          </div>
          <h2 class="mod-row__title">
            <a href="<%= detailUrl %>"><%= escapeHtml(recipe.getName()) %></a>
          </h2>
          <p class="mod-row__meta">
            <span>Par <%= escapeHtml(authorName) %></span>
            <% if (recipe.getCreationDate() != null) { %>
            <span>&middot; Soumise le <%= dateFormat.format(recipe.getCreationDate()) %></span>
            <% } %>
          </p>
        </div>

        <div class="mod-row__actions">
          <a href="<%= detailUrl %>" class="btn">Consulter</a>
        </div>
      </article>
      <% } %>
    </div>
  </form>

  <% if (recipePage.getTotalPages() > 1) {
  int currentPage = recipePage.getCurrentPage();
  int totalPages = recipePage.getTotalPages();
  %>
  <nav class="pagination" aria-label="Pagination">
    <% if (currentPage > 1) { %>
    <a href="<%= escapeHtml(buildPageUrl(basePath, request.getParameterMap(), currentPage - 1)) %>" class="btn">
      &larr; Précédent
    </a>
    <% } else { %>
    <span class="btn btn--disabled">&larr; Précédent</span>
    <% } %>

    <span class="pagination__info"><%= currentPage %> / <%= totalPages %></span>

    <% if (currentPage < totalPages) { %>
    <a href="<%= escapeHtml(buildPageUrl(basePath, request.getParameterMap(), currentPage + 1)) %>" class="btn">
      Suivant &rarr;
    </a>
    <% } else { %>
    <span class="btn btn--disabled">Suivant &rarr;</span>
    <% } %>
  </nav>
  <% } %>
  <% } %>
  <% } %>
  <% } %>
</main>

<jsp:include page="/WEB-INF/views/partials/footer.jsp"/>
</body>
</html>