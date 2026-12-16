package be.lesdalton.webapp.servlets;

import be.lesdalton.models.RecipePage;
import be.lesdalton.models.Tag;
import be.lesdalton.search.RecipeSearchCriteria;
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
        String pageStr = trimToNull(req.getParameter("page"));
        int page = 1;
        if (pageStr != null) {
            try {
                page = Math.max(1, Integer.parseInt(pageStr.trim()));
            } catch (NumberFormatException e) {
            }
        }

        String mode = trimToNull(req.getParameter("mode"));
        String keyword = trimToNull(req.getParameter("keyword"));
        String author = trimToNull(req.getParameter("author"));
        String fullText = trimToNull(req.getParameter("fullText"));
        String status = trimToNull(req.getParameter("status"));
        String sortBy = trimToNull(req.getParameter("sortBy"));
        String sortDir = trimToNull(req.getParameter("sortDir"));

        List<String> ingredients = parseIngredients(req.getParameterValues("ingredient"));
        List<Integer> tagIds = parseTagIds(req.getParameterValues("tagId"));

        LocalDate publishedFrom = null;
        String publishedFromParam = trimToNull(req.getParameter("publishedFrom"));
        if (publishedFromParam != null) {
            try {
                publishedFrom = LocalDate.parse(publishedFromParam);
            } catch (DateTimeParseException e) {
                req.setAttribute("error", "Format de date invalide.");
            }
        }

        HttpSession session = req.getSession(false);
        String apiKey = (session != null) ? (String) session.getAttribute("apiKey") : null;

        RecipeSearchCriteria criteria = RecipeSearchCriteria.newBuilder()
                .keyword(keyword)
                .ingredients(ingredients)
                .tagIds(tagIds)
                .author(author)
                .fullText(fullText)
                .publishedFrom(publishedFrom)
                .status(status)
                .sortBy(sortBy != null ? sortBy : "DATE")
                .sortDir(sortDir != null ? sortDir : "DESC")
                .page(page)
                .build();

        req.setAttribute("mode", "advanced".equals(mode) ? "advanced" : "simple");
        req.setAttribute("criteria", criteria);
        req.setAttribute("availableTags", getAvailableTags());

        if (req.getAttribute("error") == null) {
            try {
                RecipePage recipePage = recipeDao.findRecipes(criteria, apiKey);
                req.setAttribute("recipePage", recipePage);
                System.out.println(recipePage.getRecipes().get(1).getStatus().getName());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                req.setAttribute("error", "La requête vers l'API a été interrompue.");
            } catch (Exception e) {
                req.setAttribute("error", e.getMessage() != null ? e.getMessage() : "Impossible de charger les recettes.");
            }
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

    private String trimToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }

    private List<String> parseIngredients(String[] rawValues) {
        List<String> result = new ArrayList<>();
        if (rawValues == null) {
            return result;
        }
        for (String raw : rawValues) {
            if (raw != null && !raw.isBlank()) {
                Arrays.stream(raw.split(","))
                        .map(String::trim)
                        .filter(s -> !s.isEmpty())
                        .forEach(result::add);
            }
        }
        return result;
    }

    private List<Integer> parseTagIds(String[] rawValues) {
        List<Integer> result = new ArrayList<>();
        if (rawValues == null) {
            return result;
        }
        for (String raw : rawValues) {
            if (raw != null && !raw.isBlank()) {
                try {
                    result.add(Integer.parseInt(raw.trim()));
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return result;
    }
}