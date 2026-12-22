package be.lesdalton.webapp.servlets;

import be.lesdalton.enums.ScopeEnum;
import be.lesdalton.models.Recipe;
import be.lesdalton.models.RecipePage;
import be.lesdalton.models.Tag;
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
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@WebServlet("/recipes/explore")
public class ExploreRecipesServlet extends HttpServlet {

    @Inject
    private RecipeDao recipeDao;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("basePath", req.getContextPath() + "/recipes/explore");
        req.setAttribute("showStatusBadge", false);
        req.setAttribute("availableTags", getAvailableTags());
        req.setAttribute("emptyMessage", "Essayez de retirer un ingrédient, d'élargir vos critères ou de réinitialiser les filtres.");

        try {
            RecipeSearchCriteria criteria = RecipeSearchCriteria.newBuilder()
                    .keyword(req.getParameter("keyword"))
                    .ingredients(splitIngredients(req.getParameter("ingredient")))
                    .tagIds(toIntegers(req.getParameterValues("tagId")))
                    .fullText(req.getParameter("fullText"))
                    .publishedFrom(req.getParameter("publishedFrom"))
                    .author(req.getParameter("author"))
                    .sortBy(valueOr(req.getParameter("sortBy"), "PUBLICATION_DATE"))
                    .sortDir(valueOr(req.getParameter("sortDir"), "DESC"))
                    .page(parsePage(req.getParameter("page")))
                    .build();
            req.setAttribute("criteria", criteria);

            HttpSession session = req.getSession(false);
            String apiKey = (session != null) ? (String) session.getAttribute("apiKey") : null;

            RecipePage recipePage = Recipe.findRecipes(recipeDao, criteria, ScopeEnum.PUBLIC, apiKey);
            req.setAttribute("recipePage", recipePage);
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage());
        } catch (Exception e) {
            req.setAttribute("error", "Impossible de charger les recettes : " + e.getMessage());
        }

        req.getRequestDispatcher("/WEB-INF/views/explore-recipes.jsp").forward(req, resp);
    }

    private List<Tag> getAvailableTags() {
        // TODO : Replace by real found tags
        return List.of(
                new Tag(1, "Entrée"),
                new Tag(2, "Plat"),
                new Tag(3, "Dessert")
        );
    }

    private int parsePage(String value) {
        if (value == null || value.isBlank()) return 1;
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Numéro de page invalide");
        }
    }

    private String valueOr(String value, String defaultValue) {
        return (value == null || value.isBlank()) ? defaultValue : value.trim();
    }

    private List<String> splitIngredients(String raw) {
        List<String> result = new ArrayList<>();
        if (raw != null) {
            for (String s : raw.split(",")) {
                if (!s.isBlank()) result.add(s.trim());
            }
        }
        return result;
    }

    private List<Integer> toIntegers(String[] raw) {
        List<Integer> result = new ArrayList<>();
        if (raw != null) {
            for (String s : raw) {
                try {
                    result.add(Integer.parseInt(s.trim()));
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("Identifiant de famille invalide");
                }
            }
        }
        return result;
    }
}