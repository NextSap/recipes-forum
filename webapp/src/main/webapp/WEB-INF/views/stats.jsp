<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="be.lesdalton.models.Recipe" %>
<%@ page import="be.lesdalton.dto.StatsDto" %>
<%@ page import="be.lesdalton.webapp.utils.HtmlUtils" %>
<%@ page import="java.util.List" %>
<%
  String ctx = request.getContextPath();

  String message = (String) request.getAttribute("message");
  String error = (String) request.getAttribute("error");

  StatsDto stats = (StatsDto) request.getAttribute("stats");

  String formattedComputedAt = null;
  if (stats != null && stats.isCalculated() && stats.getComputedAt() != null) {
    String rawDate = stats.getComputedAt().toString();
    formattedComputedAt = rawDate.length() >= 16 ? rawDate.substring(0, 16).replace("T", " à ") : rawDate;
  }

  List<Recipe> topRecipes = (stats != null && stats.getTopRecipes() != null) ? stats.getTopRecipes() : List.of();

  long maxViews = 0;
  for (Recipe recipe : topRecipes) {
    if (recipe.getViewsCount() > maxViews) {
      maxViews = recipe.getViewsCount();
    }
  }
%>
<!DOCTYPE html>
<html lang="fr">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Statistiques — À table.</title>
  <link rel="preconnect" href="https://fonts.googleapis.com">
  <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
  <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&family=Playfair+Display:wght@700&display=swap"
        rel="stylesheet">
  <link rel="stylesheet" href="<%= ctx %>/styles/app.css">
  <link rel="stylesheet" href="<%= ctx %>/styles/view-all-recipe.css">
  <link rel="stylesheet" href="<%= ctx %>/styles/explore-recipes.css">
  <link rel="stylesheet" href="<%= ctx %>/styles/stats.css">
  <link rel="stylesheet" href="<%= ctx %>/styles/responsive.css">
</head>
<body>
<jsp:include page="/WEB-INF/views/partials/header.jsp"/>

<main class="container">
  <section class="recipes-head">
    <p class="eyebrow">Administration</p>
    <h1 class="page-title">Statistiques du forum</h1>
    <p class="explore-subtitle">Consultez les indicateurs clés du forum et le classement des recettes les plus vues.</p>
  </section>

  <% if (message != null && !message.isBlank()) { %>
  <p class="message message--success" role="status"><%= HtmlUtils.escape(message) %></p>
  <% } %>

  <% if (error != null && !error.isBlank()) { %>
  <p class="message message--error" role="alert"><%= HtmlUtils.escape(error) %></p>
  <% } %>

  <section class="stats-toolbar" aria-label="Actualisation des statistiques">
    <div class="stats-toolbar__info">
      <% if (stats != null && stats.isCalculated() && formattedComputedAt != null) { %>
      <span class="stats-toolbar__dot stats-toolbar__dot--ok" aria-hidden="true"></span>
      <p class="stats-toolbar__text">
        Dernier calcul : <strong><%= HtmlUtils.escape(formattedComputedAt) %></strong>
      </p>
      <% } else if (stats != null) { %>
      <span class="stats-toolbar__dot" aria-hidden="true"></span>
      <p class="stats-toolbar__text">
        Aucune statistique n'a encore été calculée. Cliquez sur « Recalculer ».
      </p>
      <% } else { %>
      <span class="stats-toolbar__dot" aria-hidden="true"></span>
      <p class="stats-toolbar__text">Indicateurs indisponibles pour le moment.</p>
      <% } %>
    </div>

    <form method="post" action="<%= ctx %>/modo/stats" class="stats-toolbar__form">
      <button type="submit" class="btn-primary">
        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor"
             stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
          <path d="M21 12a9 9 0 1 1-9-9c2.52 0 4.93 1 6.74 2.74L21 8"/>
          <path d="M21 3v5h-5"/>
        </svg>
        Recalculer
      </button>
    </form>
  </section>

  <% if (stats != null) { %>
  <% if (stats.isCalculated()) { %>
  <section class="stats-grid" aria-label="Indicateurs clés">
    <article class="stat-card">
      <div class="stat-card__top">
        <span class="stat-card__label">Recettes publiées</span>
        <span class="stat-card__icon stat-card__icon--published" aria-hidden="true">
              <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor"
                   stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round">
                <path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"/>
                <path d="m9 11 3 3L22 4"/>
              </svg>
            </span>
      </div>
      <p class="stat-card__value"><%= stats.getPublishedCount() %></p>
      <p class="stat-card__hint">Accessibles aux visiteurs</p>
    </article>

    <article class="stat-card">
      <div class="stat-card__top">
        <span class="stat-card__label">Recettes à valider</span>
        <span class="stat-card__icon stat-card__icon--pending" aria-hidden="true">
              <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor"
                   stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round">
                <circle cx="12" cy="12" r="10"/>
                <path d="M12 6v6l4 2"/>
              </svg>
            </span>
      </div>
      <p class="stat-card__value"><%= stats.getToValidateCount() %></p>
      <p class="stat-card__hint">En attente de modération</p>
    </article>

    <article class="stat-card">
      <div class="stat-card__top">
        <span class="stat-card__label">Recettes inactives</span>
        <span class="stat-card__icon stat-card__icon--inactive" aria-hidden="true">
              <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor"
                   stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round">
                <path d="M17.94 17.94A10.07 10.07 0 0 1 12 20c-7 0-11-8-11-8a18.45 18.45 0 0 1 5.06-5.94"/>
                <path d="M9.9 4.24A9.12 9.12 0 0 1 12 4c7 0 11 8 11 8a18.5 18.5 0 0 1-2.16 3.19"/>
                <line x1="1" y1="1" x2="23" y2="23"/>
              </svg>
            </span>
      </div>
      <p class="stat-card__value"><%= stats.getInactiveCount() %></p>
      <p class="stat-card__hint">Sans consultation récente</p>
    </article>

    <article class="stat-card stat-card--accent">
      <div class="stat-card__top">
        <span class="stat-card__label">Vues totales</span>
        <span class="stat-card__icon stat-card__icon--views" aria-hidden="true">
              <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor"
                   stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round">
                <path d="M2 12s3-7 10-7 10 7 10 7-3 7-10 7-10-7-10-7Z"/>
                <circle cx="12" cy="12" r="3"/>
              </svg>
            </span>
      </div>
      <p class="stat-card__value"><%= stats.getTotalViews() %></p>
      <p class="stat-card__hint">Consultations cumulées</p>
    </article>
  </section>
  <% } else { %>
  <section class="empty-state stats-empty-kpis">
    <h2 class="empty-state__title">En attente du premier calcul</h2>
    <p class="empty-state__text">
      Lancez un recalcul pour afficher les compteurs par statut ainsi que le total des vues du forum.
    </p>
  </section>
  <% } %>

  <section class="stats-leaderboard" aria-labelledby="top-recipes-title">
    <div class="stats-leaderboard__head">
      <p class="eyebrow">Palmarès</p>
      <h2 id="top-recipes-title" class="stats-leaderboard__title">Top 3 des recettes les plus vues</h2>
    </div>

    <% if (topRecipes.isEmpty()) { %>
    <div class="stats-leaderboard__empty">
      <p>Aucune recette publiée pour le moment.</p>
    </div>
    <% } else { %>
    <ol class="leaderboard-list">
      <%
      int rank = 1;
      for (Recipe recipe : topRecipes) {
      long views = recipe.getViewsCount();
      int barPercent = (maxViews > 0) ? (int) Math.round((views * 100.0) / maxViews) : 0;
      String rankModifier = (rank == 1) ? "leaderboard-rank--first"
      : (rank == 2) ? "leaderboard-rank--second" : "";
      %>
      <li>
        <a href="<%= ctx %>/recipes/<%= recipe.getId() %>" class="leaderboard-item">
                <span class="leaderboard-rank <%= rankModifier %>" aria-label="Rang <%= rank %>">
                  <%= rank %>
                </span>

          <div class="leaderboard-item__body">
            <span class="leaderboard-item__name"><%= HtmlUtils.escape(recipe.getName()) %></span>
            <div class="leaderboard-bar" aria-hidden="true">
              <span class="leaderboard-bar__fill" style="width: <%= barPercent %>%;"></span>
            </div>
          </div>

          <span class="leaderboard-views">
                  <%= views %> vue<%= views > 1 ? "s" : "" %>
                </span>
          <span class="leaderboard-arrow" aria-hidden="true">&rarr;</span>
        </a>
      </li>
      <%
      rank++;
      }
      %>
    </ol>
    <% } %>
  </section>
  <% } %>
</main>

<jsp:include page="/WEB-INF/views/partials/footer.jsp"/>
</body>
</html>