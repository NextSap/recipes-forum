package be.lesdalton.webapp.servlets;

import be.lesdalton.dto.RecipePageDto;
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

@WebServlet
public class HomeRecipesServlet extends HttpServlet {

    @Inject
    private RecipeDao recipeDao;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);

        if (session != null) {
            java.util.Enumeration<String> nomsAttributs = session.getAttributeNames();

            while (nomsAttributs.hasMoreElements()) {
                String cle = nomsAttributs.nextElement();
                Object valeur = session.getAttribute(cle);

                // Affiche dans la console serveur ou dans la réponse HTTP
                System.out.println("=================== SESSION =================== " + cle + " = " + valeur);
            }
        }

        req.setAttribute("basePath", req.getContextPath() + "/recipes/home");
        req.setAttribute("showStatusBadge", false);
        req.setAttribute("emptyMessage", "Aucune recette publiée pour le moment.");

        try {
            RecipeSearchCriteria criteria = RecipeSearchCriteria.newBuilder()
                    .sortBy("PUBLICATION_DATE")
                    .sortDir("DESC")
                    .page(parsePage(req.getParameter("page")))
                    .build();

            RecipePage recipePage = Recipe.findRecipes(recipeDao, criteria, ScopeEnum.PUBLIC, null);
            req.setAttribute("recipePage", recipePage);
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage());
        } catch (Exception e) {
            req.setAttribute("error", "Impossible de charger les recettes : " + e.getMessage());
        }

        req.getRequestDispatcher("/WEB-INF/views/home.jsp").forward(req, resp);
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
}
