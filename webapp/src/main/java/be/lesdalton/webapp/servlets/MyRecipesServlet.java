package be.lesdalton.webapp.servlets;

import be.lesdalton.enums.ScopeEnum;
import be.lesdalton.models.Recipe;
import be.lesdalton.models.RecipePage;
import be.lesdalton.models.RecipeSearchCriteria;
import be.lesdalton.webapp.dao.RecipeDao;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

@WebServlet("/recipes/mine")
public class MyRecipesServlet extends HttpServlet {

    private static final List<String> ALLOWED_STATUSES = List.of(
            "PUBLISHED", "DRAFT", "TO_VALIDATE", "REJECTED", "ARCHIVED"
    );

    @Inject
    private RecipeDao recipeDao;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

        req.setAttribute("basePath", req.getContextPath() + "/recipes/mine");
        req.setAttribute("showStatusBadge", true);
        req.setAttribute("selectedStatus", "PUBLISHED");

        try {
            String rawStatus = req.getParameter("status");
            String status = (rawStatus == null || rawStatus.isBlank()) ? "PUBLISHED" : rawStatus.trim().toUpperCase(Locale.ROOT);

            if (!ALLOWED_STATUSES.contains(status)) {
                throw new IllegalArgumentException("Statut invalide.");
            }

            req.setAttribute("selectedStatus", status);
            req.setAttribute("emptyMessage", switch (status) {
                case "DRAFT" -> "Vous n'avez aucun brouillon.";
                case "TO_VALIDATE" -> "Vous n'avez aucune recette en attente de validation.";
                case "REJECTED" -> "Vous n'avez aucune recette refusée.";
                case "ARCHIVED" -> "Vous n'avez aucune recette archivée.";
                default -> "Vous n'avez encore aucune recette publiée.";
            });

            String sortBy = "PUBLISHED".equals(status) ? "PUBLICATION_DATE" : "CREATION_DATE";

            int page= 1;
            if (req.getParameter("page") != null && !req.getParameter("page").isBlank())
            {
                try {
                    page = Integer.parseInt(req.getParameter("page").trim());
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("Numéro de page invalide");
                }
            }

            RecipeSearchCriteria criteria = RecipeSearchCriteria.newBuilder()
                    .status(status)
                    .sortBy(sortBy)
                    .sortDir("DESC")
                    .page(page)
                    .build();

            HttpSession session = req.getSession(false);
            String apiKey = (session != null) ? (String) session.getAttribute("apiKey") : null;

            RecipePage recipePage = Recipe.findRecipes(recipeDao, criteria, ScopeEnum.MINE, apiKey);
            req.setAttribute("recipePage", recipePage);
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage());
        } catch (Exception e) {
            req.setAttribute("error", "Impossible de charger les recettes : " + e.getMessage());
        }

        req.getRequestDispatcher("/WEB-INF/views/my-recipes.jsp").forward(req, resp);
    }
}
