<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="be.lesdalton.models.Recipe" %>
<%@ page import="be.lesdalton.models.RecipePage" %>
<%@ page import="be.lesdalton.models.Tag" %>
<%@ page import="java.text.SimpleDateFormat" %>
<%@ page import="java.util.Base64" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.Locale" %>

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

private String formatAuthor(Recipe recipe) {
  if (recipe == null || recipe.getUser() == null) {
    return "Auteur inconnu";
  }
  String fn = recipe.getUser().getFirstname() != null ? recipe.getUser().getFirstname() : "";
  String ln = recipe.getUser().getLastname() != null ? recipe.getUser().getLastname() : "";
  String full = (fn + " " + ln).trim();
  return full.isEmpty() ? "Auteur inconnu" : full;
}

private String encodePhoto(Recipe recipe) {
  if (recipe == null || recipe.getPhoto() == null || recipe.getPhoto().length == 0) {
    return null;
  }
  return Base64.getEncoder().encodeToString(recipe.getPhoto());
}
%>

<%
String ctx = request.getContextPath();
request.setAttribute("activeNav", "home");

RecipePage recipePage = (RecipePage) request.getAttribute("recipePage");
boolean isLoggedIn = (session != null && session.getAttribute("currentUser") != null);
boolean isFirstPage = (recipePage == null || recipePage.getCurrentPage() <= 1);
int totalRecipes = (recipePage != null) ? recipePage.getTotalElements() : 0;

// Sélectionne la recette la plus consultée de la page pour la mise en avant
Recipe featuredRecipe = null;
if (isFirstPage && recipePage != null && !recipePage.isEmpty()) {
for (Recipe candidate : recipePage.getRecipes()) {
if (featuredRecipe == null || candidate.getViewsCount() > featuredRecipe.getViewsCount()) {
featuredRecipe = candidate;
}
}
}

String featuredPhoto = encodePhoto(featuredRecipe);
SimpleDateFormat editorialDate = new SimpleDateFormat("d MMMM yyyy", Locale.FRENCH);

@SuppressWarnings("unchecked")
List<Tag> availableTags = (List<Tag>) request.getAttribute("availableTags");
  if (availableTags == null || availableTags.isEmpty()) {
  availableTags = List.of(
  new Tag(1, "Entrée"),
  new Tag(2, "Plat"),
  new Tag(3, "Dessert")
  );
  }
  %>
  <!DOCTYPE html>
  <html lang="fr">
  <head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>À table. — Recettes maison partagées par la communauté</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&family=Playfair+Display:ital,wght@0,700;1,600&display=swap"
          rel="stylesheet">
    <link rel="stylesheet" href="<%= ctx %>/styles/app.css">
    <link rel="stylesheet" href="<%= ctx %>/styles/view-all-recipe.css">
    <link rel="stylesheet" href="<%= ctx %>/styles/explore-recipes.css">
    <link rel="stylesheet" href="<%= ctx %>/styles/home.css">
    <link rel="stylesheet" href="<%= ctx %>/styles/responsive.css">
  </head>
  <body class="home-page">
  <jsp:include page="/WEB-INF/views/partials/header.jsp"/>

  <main>
    <% if (isFirstPage) { %>
    <!-- ==================== HERO ÉDITORIAL ==================== -->
    <section class="home-hero">
      <div class="home-hero__inner">
        <div class="home-hero__content">
                    <span class="hero-badge">
                        <span class="hero-badge__dot" aria-hidden="true"></span>
                        Forum culinaire communautaire
                    </span>

          <h1 class="home-hero__title">
            La cuisine de tous les jours, <em>partagée</em> avec soin.
          </h1>

          <p class="home-hero__subtitle">
            Découvrez des recettes testées, validées et illustrées par des passionnés.
            Des classiques du dimanche aux idées rapides pour ce soir.
          </p>

          <div class="home-hero__actions">
            <a href="<%= ctx %>/recipes/explore" class="btn-primary btn-lg">
              Explorer les recettes
              <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor"
                   stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                <path d="M5 12h14"/>
                <path d="m12 5 7 7-7 7"/>
              </svg>
            </a>

            <% if (isLoggedIn) { %>
            <a href="<%= ctx %>/recipes/create" class="btn btn-lg">
              Publier une recette
            </a>
            <% } else { %>
            <a href="<%= ctx %>/login" class="btn btn-lg">
              Rejoindre la cuisine
            </a>
            <% } %>
          </div>

          <dl class="home-hero__stats">
            <div class="hero-stat">
              <dt><%= totalRecipes %></dt>
              <dd>recette<%= totalRecipes > 1 ? "s" : "" %> publiée<%= totalRecipes > 1 ? "s" : "" %></dd>
            </div>
            <div class="hero-stat">
              <dt>100&nbsp;%</dt>
              <dd>relues par la modération</dd>
            </div>
            <div class="hero-stat">
              <dt>Étape par étape</dt>
              <dd>ingrédients &amp; préparations</dd>
            </div>
          </dl>
        </div>

        <!-- Carte vedette dynamique -->
        <div class="home-hero__showcase">
          <% if (featuredRecipe != null) {
          String featuredUrl = ctx + "/recipes?id=" + featuredRecipe.getId();
          %>
          <article class="featured-card">
            <a href="<%= featuredUrl %>" class="featured-card__link">
              <div class="featured-card__media">
                <% if (featuredPhoto != null) { %>
                <img src="data:image/jpeg;base64,<%= featuredPhoto %>"
                     alt="<%= escapeHtml(featuredRecipe.getName()) %>"
                     class="featured-card__img">
                <% } else { %>
                <div class="featured-card__placeholder" aria-hidden="true">
                  <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.4"
                       stroke-linecap="round" stroke-linejoin="round">
                    <path d="M12 3c-3 0-5.5 2-5.5 4.8 0 1.4.7 2.7 1.7 3.5V19a2 2 0 0 0 2 2h3.6a2 2 0 0 0 2-2v-7.7c1-.8 1.7-2.1 1.7-3.5C17.5 5 15 3 12 3Z"/>
                    <path d="M8.5 14h7"/>
                  </svg>
                </div>
                <% } %>
                <span class="featured-card__ribbon">La plus consultée</span>
              </div>

              <div class="featured-card__body">
                <% if (featuredRecipe.getTags() != null && !featuredRecipe.getTags().isEmpty()) { %>
                <ul class="tag-list">
                  <% int tagShown = 0;
                  for (Tag tag : featuredRecipe.getTags()) {
                  if (tagShown >= 3) break; %>
                  <li class="tag"><%= escapeHtml(tag.getName()) %></li>
                  <%     tagShown++;
                  } %>
                </ul>
                <% } %>

                <h2 class="featured-card__title"><%= escapeHtml(featuredRecipe.getName()) %></h2>

                <div class="featured-card__meta">
                  <span>Par <strong><%= escapeHtml(formatAuthor(featuredRecipe)) %></strong></span>
                  <span class="featured-card__views"><%= featuredRecipe.getViewsCount() %> vue(s)</span>
                </div>

                <% if (featuredRecipe.getPublicationDate() != null) { %>
                <p class="featured-card__date">
                  Publiée le <%= editorialDate.format(featuredRecipe.getPublicationDate()) %>
                </p>
                <% } %>

                <span class="featured-card__cta">
                                        Lire la recette &rarr;
                                    </span>
              </div>
            </a>
          </article>
          <% } else { %>
          <div class="featured-card featured-card--empty">
            <div class="featured-card__media">
              <div class="featured-card__placeholder" aria-hidden="true">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.4"
                     stroke-linecap="round" stroke-linejoin="round">
                  <path d="M12 3c-3 0-5.5 2-5.5 4.8 0 1.4.7 2.7 1.7 3.5V19a2 2 0 0 0 2 2h3.6a2 2 0 0 0 2-2v-7.7c1-.8 1.7-2.1 1.7-3.5C17.5 5 15 3 12 3Z"/>
                  <path d="M8.5 14h7"/>
                </svg>
              </div>
            </div>
            <div class="featured-card__body">
              <h2 class="featured-card__title">Les fourneaux chauffent</h2>
              <p class="featured-card__date">Les premières recettes de la communauté apparaîtront ici très bientôt.</p>
            </div>
          </div>
          <% } %>
        </div>
      </div>
    </section>

    <!-- ==================== ACCÈS RAPIDE PAR FAMILLE ==================== -->
    <section class="home-categories" aria-label="Parcourir par famille">
      <div class="home-section__inner">
        <div class="home-categories__row">
          <span class="home-categories__label">Parcourir par envie</span>
          <div class="home-categories__pills">
            <% for (Tag tag : availableTags) { %>
            <a href="<%= ctx %>/recipes/explore?tagId=<%= tag.getId() %>" class="category-pill">
              <%= escapeHtml(tag.getName()) %>
            </a>
            <% } %>
            <a href="<%= ctx %>/recipes/explore" class="category-pill category-pill--all">
              Toutes les familles &rarr;
            </a>
          </div>
        </div>
      </div>
    </section>
    <% } %>

    <!-- ==================== LISTE DES RECETTES ==================== -->
    <section class="home-recipes">
      <div class="home-section__inner">
        <div class="home-section__head">
          <div>
            <span class="eyebrow"><%= isFirstPage ? "Fraîchement publiées" : "Catalogue" %></span>
            <h2 class="home-section__title">
              <%= isFirstPage ? "Les dernières recettes" : "Toutes les recettes publiées" %>
            </h2>
          </div>
          <a href="<%= ctx %>/recipes/explore" class="section-link">
            Recherche avancée &amp; filtres &rarr;
          </a>
        </div>

        <jsp:include page="/WEB-INF/views/partials/recipes-grid.jsp"/>
      </div>
    </section>

    <% if (isFirstPage) { %>
    <!-- ==================== COMMENT ÇA FONCTIONNE ==================== -->
    <section class="home-steps">
      <div class="home-section__inner">
        <div class="home-steps__head">
          <span class="eyebrow">Un forum de qualité</span>
          <h2 class="home-section__title">Comment fonctionne À table. ?</h2>
        </div>

        <div class="steps-grid">
          <article class="step-card">
            <span class="step-card__num" aria-hidden="true">01</span>
            <div class="step-card__icon" aria-hidden="true">
              <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor"
                   stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
                <path d="M12 20h9"/>
                <path d="M16.5 3.5a2.12 2.12 0 1 1 3 3L7 19l-4 1 1-4Z"/>
              </svg>
            </div>
            <h3 class="step-card__title">Rédigez à votre rythme</h3>
            <p class="step-card__text">
              Ajoutez vos ingrédients, vos étapes et une photo en brouillon avant de soumettre votre recette quand elle est prête.
            </p>
          </article>

          <article class="step-card">
            <span class="step-card__num" aria-hidden="true">02</span>
            <div class="step-card__icon" aria-hidden="true">
              <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor"
                   stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
                <path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10Z"/>
                <path d="m9 12 2 2 4-4"/>
              </svg>
            </div>
            <h3 class="step-card__title">Relecture &amp; validation</h3>
            <p class="step-card__text">
              Chaque recette soumise est vérifiée par un modérateur indépendant pour garantir des fiches claires et fiables.
            </p>
          </article>

          <article class="step-card">
            <span class="step-card__num" aria-hidden="true">03</span>
            <div class="step-card__icon" aria-hidden="true">
              <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor"
                   stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
                <circle cx="11" cy="11" r="8"/>
                <path d="m21 21-4.3-4.3"/>
              </svg>
            </div>
            <h3 class="step-card__title">Partagez &amp; inspirez</h3>
            <p class="step-card__text">
              Une fois publiée, votre recette devient accessible à tous et peut être trouvée par nom, famille ou ingrédient.
            </p>
          </article>
        </div>
      </div>
    </section>

    <!-- ==================== BANDEAU CTA FINAL ==================== -->
    <section class="home-cta">
      <div class="home-section__inner">
        <div class="cta-banner">
          <div class="cta-banner__text">
            <span class="eyebrow cta-banner__eyebrow">Votre tour en cuisine</span>
            <h2 class="cta-banner__title">Une recette fétiche à partager&nbsp;?</h2>
            <p class="cta-banner__subtitle">
              Rejoignez la communauté pour publier vos plats, suivre vos brouillons et inspirer les prochaines tablées.
            </p>
          </div>
          <div class="cta-banner__actions">
            <% if (isLoggedIn) { %>
            <a href="<%= ctx %>/recipes/create" class="btn-cta-light btn-lg">Créer une recette</a>
            <a href="<%= ctx %>/recipes/mine" class="btn-cta-ghost btn-lg">Voir mes recettes</a>
            <% } else { %>
            <a href="<%= ctx %>/login" class="btn-cta-light btn-lg">Se connecter</a>
            <a href="<%= ctx %>/recipes/explore" class="btn-cta-ghost btn-lg">Explorer d'abord</a>
            <% } %>
          </div>
        </div>
      </div>
    </section>
    <% } %>
  </main>

  <jsp:include page="/WEB-INF/views/partials/footer.jsp"/>
  </body>
  </html>