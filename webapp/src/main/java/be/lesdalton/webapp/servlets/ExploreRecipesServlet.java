package be.lesdalton.webapp.servlets;

import be.lesdalton.enums.ScopeEnum;
import be.lesdalton.models.*;
import be.lesdalton.webapp.dao.RecipeDao;
import be.lesdalton.webapp.dao.TagDao;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import static be.lesdalton.webapp.utils.ServletUtils.parsePage;
import static be.lesdalton.webapp.utils.ServletUtils.splitIngredients;
import static be.lesdalton.webapp.utils.ServletUtils.toIntegers;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

@WebServlet("/recipes/explore")
public class ExploreRecipesServlet extends HttpServlet {

    @Inject
    private RecipeDao recipeDao;

    @Inject
    private TagDao tagDao;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("emptyMessage", "Essayez de retirer un ingrédient, d'élargir vos critères ou de réinitialiser les filtres.");

        HttpSession session = req.getSession(false);
        Object rawUser = (session != null) ? session.getAttribute("currentUser") : null;
        boolean isStaff = (rawUser instanceof User currentUser) && currentUser.isAuthorized("MODO");

        String rawStatus = req.getParameter("status");
        String status;
        if (isStaff) {
            status = (rawStatus == null || rawStatus.isBlank()) ? null : rawStatus.trim().toUpperCase(Locale.ROOT);
        } else {
            status = "PUBLISHED";
        }

        String apiKey = (session != null) ? (String) session.getAttribute("apiKey") : null;

        req.setAttribute("canFilterByStatus", isStaff);
        req.setAttribute("showStatusBadge", isStaff);

        try {
            req.setAttribute("availableTags", Tag.findAll(tagDao));

            RecipeSearchCriteria criteria = RecipeSearchCriteria.newBuilder()
                    .keyword(req.getParameter("keyword"))
                    .ingredients(splitIngredients(req.getParameter("ingredient")))
                    .tagIds(toIntegers(req.getParameterValues("tagId")))
                    .fullText(req.getParameter("fullText"))
                    .publishedFrom(req.getParameter("publishedFrom"))
                    .status(status)
                    .author(req.getParameter("author"))
                    .sortBy(req.getParameter("sortBy"))
                    .sortDir(req.getParameter("sortDir"))
                    .page(parsePage(req.getParameter("page")))
                    .build();
            req.setAttribute("criteria", criteria);

            RecipePage recipePage = Recipe.findRecipes(recipeDao, criteria, isStaff ? ScopeEnum.STAFF : ScopeEnum.PUBLIC, apiKey);
            req.setAttribute("recipePage", recipePage);

        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage());
        } catch (Exception e) {
            req.setAttribute("error", "Impossible de charger les recettes : " + e.getMessage());
        }

        req.getRequestDispatcher("/WEB-INF/views/explore-recipes.jsp").forward(req, resp);
    }

    private int parsePage(String value) {
        if (value == null || value.isBlank()) return 1;
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Numéro de page invalide");
        }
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
    private List<Tag> getAvailableTags() {
        // TODO : Replace by real found tags
        return List.of(
                new Tag(1, "Entrée"),
                new Tag(2, "Plat"),
                new Tag(3, "Dessert")
        );
    }
}