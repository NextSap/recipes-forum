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

private String formatStatusLabel(String status) {
  if (status == null) return "";

  return switch (status.toUpperCase()) {
    case "DRAFT" -> "Brouillon";
    case "TO_VALIDATE" -> "À valider";
    case "PUBLISHED" -> "Publiée";
    case "REJECTED" -> "Refusée";
    case "ARCHIVED" -> "Archivée";
    default -> status;
  };
}

private String formatStatusCss(String status) {
  if (status == null) return "";

  return switch (status.toUpperCase()) {
    case "DRAFT" -> "status-badge--draft";
    case "TO_VALIDATE" -> "status-badge--pending";
    case "PUBLISHED" -> "status-badge--published";
    case "REJECTED" -> "status-badge--rejected";
    case "ARCHIVED" -> "status-badge--archived";
    default -> "";
  };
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
String gridCtx = request.getContextPath();
RecipePage recipePage = (RecipePage) request.getAttribute("recipePage");
String error = (String) request.getAttribute("error");
boolean showStatusBadge = Boolean.TRUE.equals(request.getAttribute("showStatusBadge"));

String basePath = (String) request.getAttribute("basePath");
if (basePath == null || basePath.isBlank()) {
  Object forwardedUri = request.getAttribute("jakarta.servlet.forward.request_uri");
  basePath = (forwardedUri != null) ? forwardedUri.toString() : request.getRequestURI();
}

String emptyTitle = (String) request.getAttribute("emptyTitle");
if (emptyTitle == null || emptyTitle.isBlank()) {
  emptyTitle = "Aucune recette trouvée";
}
String emptyMessage = (String) request.getAttribute("emptyMessage");
if (emptyMessage == null || emptyMessage.isBlank()) {
  emptyMessage = "Aucune recette à afficher pour le moment.";
}

SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
%>

<% if (error != null && !error.isBlank()) { %>
  <p class="message message--error" role="alert"><%= escapeHtml(error) %></p>
<% } %>

<% if (recipePage != null) { %>
  <div class="results-toolbar">
    <p class="recipes-count">
      <strong><%= recipePage.getTotalElements() %></strong> recette(s) trouvée(s)
    </p>
    <% if (!recipePage.isEmpty()) { %>
      <p class="recipes-count">
        Page <%= recipePage.getCurrentPage() %> sur <%= recipePage.getTotalPages() %>
      </p>
    <% } %>
  </div>

  <% if (recipePage.isEmpty()) { %>
    <div class="empty-state">
      <h2 class="empty-state__title"><%= escapeHtml(emptyTitle) %></h2>
      <p class="empty-state__text"><%= escapeHtml(emptyMessage) %></p>
    </div>
  <% } else { %>
    <div class="recipe-grid">
      <% for (Recipe recipe : recipePage.getRecipes()) {
        String statusRaw = (recipe.getStatus() != null && recipe.getStatus().getName() != null) ? recipe.getStatus().getName() : "";

        byte[] photoBytes = recipe.getPhoto();
        String photoBase64 = (photoBytes != null && photoBytes.length > 0) ? Base64.getEncoder().encodeToString(photoBytes) : null;

        String authorName = "Auteur inconnu";
        if (recipe.getUser() != null) {
          String fn = recipe.getUser().getFirstname() != null ? recipe.getUser().getFirstname() : "";
          String ln = recipe.getUser().getLastname() != null ? recipe.getUser().getLastname() : "";
          String full = (fn + " " + ln).trim();
          if (!full.isEmpty()) authorName = full;
        }
        %>
        <article class="recipe-card">
          <a href="<%= gridCtx %>/recipes?id=<%= recipe.getId() %>" class="recipe-card__link">
            <div class="recipe-card__photo">
              <% if (photoBase64 != null) { %>
                <img src="data:image/jpeg;base64,<%= photoBase64 %>" alt="<%= escapeHtml(recipe.getName()) %>" class="recipe-card__img">
              <% } else { %>
                <div class="recipe-card__placeholder" aria-hidden="true">
                  <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.6"
                       stroke-linecap="round" stroke-linejoin="round">
                    <rect x="3" y="4" width="18" height="16" rx="2"/>
                    <circle cx="8.5" cy="9.5" r="1.5"/>
                    <path d="M21 15l-5-5L5 20"/>
                  </svg>
                </div>
              <% } %>

              <% if (showStatusBadge && !statusRaw.isEmpty()) { %>
                <span class="status-badge <%= formatStatusCss(statusRaw) %>">
                  <%= escapeHtml(formatStatusLabel(statusRaw)) %>
                </span>
              <% } %>
            </div>

            <div class="recipe-card__body">
              <% if (recipe.getTags() != null && !recipe.getTags().isEmpty()) { %>
                <ul class="tag-list">
                  <% for (Tag tag : recipe.getTags()) { %>
                    <li class="tag"><%= escapeHtml(tag.getName()) %></li>
                  <% } %>
                </ul>
              <% } %>

              <h2 class="recipe-card__title"><%= escapeHtml(recipe.getName()) %></h2>

              <% if (recipe.getPublicationDate() != null) { %>
                <p class="recipe-card__date">Publiée le <%= dateFormat.format(recipe.getPublicationDate()) %></p>
              <% } else if (showStatusBadge && recipe.getCreationDate() != null) { %>
                <p class="recipe-card__date">Créée le <%= dateFormat.format(recipe.getCreationDate()) %></p>
              <% } %>

              <div class="recipe-card__meta">
                <span>Par <%= escapeHtml(authorName) %></span>
                <span><%= recipe.getViewsCount() %> vue(s)</span>
              </div>
            </div>
          </a>
        </article>
      <% } %>
    </div>

    <% if (recipePage.getTotalPages() > 1) {
      int currentPage = recipePage.getCurrentPage();
      int totalPages = recipePage.getTotalPages();
    %>
      <nav class="pagination" aria-label="Pagination">
      <% if (currentPage > 1) { %>
        <a href="<%= escapeHtml(buildPageUrl(basePath, request.getParameterMap(), currentPage - 1)) %>" class="btn">&larr; Précédent</a>
      <% } else { %>
        <span class="btn btn--disabled">&larr; Précédent</span>
      <% } %>

      <span class="pagination__info"><%= currentPage %> / <%= totalPages %></span>

      <% if (currentPage < totalPages) { %>
        <a href="<%= escapeHtml(buildPageUrl(basePath, request.getParameterMap(), currentPage + 1)) %>" class="btn">Suivant &rarr;</a>
      <% } else { %>
        <span class="btn btn--disabled">Suivant &rarr;</span>
      <% } %>
      </nav>
    <% } %>
  <% } %>
<% } %>