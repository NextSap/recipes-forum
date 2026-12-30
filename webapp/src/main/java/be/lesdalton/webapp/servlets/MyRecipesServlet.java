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
import java.util.Locale;

import static be.lesdalton.webapp.utils.ServletUtils.parsePage;

@WebServlet("/recipes/mine")
public class MyRecipesServlet extends HttpServlet {

    @Inject
    private RecipeDao recipeDao;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

        String status = req.getParameter("status");
        status = (status == null || status.isBlank()) ? "PUBLISHED" : status.trim().toUpperCase(Locale.ROOT);

        String sortBy = "PUBLISHED".equals(status) ? "PUBLICATION_DATE" : "CREATION_DATE";

        req.setAttribute("selectedStatus", status);
        req.setAttribute("showStatusBadge", true);
        req.setAttribute("emptyMessage", switch (status) {
            case "DRAFT" -> "Vous n'avez aucun brouillon.";
            case "TO_VALIDATE" -> "Vous n'avez aucune recette en attente de validation.";
            case "REJECTED" -> "Vous n'avez aucune recette refusée.";
            case "ARCHIVED" -> "Vous n'avez aucune recette archivée.";
            default -> "Vous n'avez encore aucune recette publiée.";
        });

        try {
            RecipeSearchCriteria criteria = RecipeSearchCriteria.newBuilder()
                    .status(status)
                    .sortBy(sortBy)
                    .sortDir("DESC")
                    .page(parsePage(req.getParameter("page")))
                    .build();

            HttpSession session = req.getSession(false);
            String apiKey = (session != null) ? (String) session.getAttribute("apiKey") : null;

            if (session != null && session.getAttribute("flashMessage") != null) {
                req.setAttribute("flashMessage", session.getAttribute("flashMessage"));
                session.removeAttribute("flashMessage");
            }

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
