package be.lesdalton.webapp.servlets;

import be.lesdalton.enums.ScopeEnum;
import be.lesdalton.models.Recipe;
import be.lesdalton.models.RecipePage;
import be.lesdalton.models.RecipeSearchCriteria;
import be.lesdalton.models.Tag;
import be.lesdalton.webapp.dao.RecipeDao;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.ArrayList;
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
        HttpSession session2 = req.getSession(false);
        if (session2 != null) {
            java.util.Enumeration<String> nomsAttributs = session2.getAttributeNames();

            while (nomsAttributs.hasMoreElements()) {
                String cle = nomsAttributs.nextElement();
                Object valeur = session2.getAttribute(cle);

                // Affiche dans la console serveur ou dans la réponse HTTP
                System.out.println("=================== SESSION =================== " + cle + " = " + valeur);
            }
        }

        req.setAttribute("basePath", req.getContextPath() + "/recipes/mine");
        req.setAttribute("showStatusBadge", true);
        req.setAttribute("selectedStatus", "PUBLISHED");

        try {
            String rawStatus = req.getParameter("status");
            String status = (rawStatus == null || rawStatus.isBlank())
                    ? "PUBLISHED"
                    : rawStatus.trim().toUpperCase(Locale.ROOT);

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

            RecipeSearchCriteria criteria = RecipeSearchCriteria.newBuilder()
                    .status(status)
                    .sortBy(sortBy)
                    .sortDir("DESC")
                    .page(parsePage(req.getParameter("page")))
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
