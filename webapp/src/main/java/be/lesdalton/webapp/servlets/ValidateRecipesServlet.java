package be.lesdalton.webapp.servlets;

import be.lesdalton.dto.RecipeSummaryDto;
import be.lesdalton.webapp.dao.RecipeDao;
import jakarta.inject.Inject;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.*;

@WebServlet("/modo/recipes")
public class ValidateRecipesServlet extends HttpServlet {
    private static final String MODO_SELECTIONS_KEY = "modo_selections";


    @Inject
    private RecipeDao recipeDao;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);

        if (session!= null && session.getAttribute("flashMessage") != null) {
            req.setAttribute("flashMessage", session.getAttribute("flashMessage"));
            session.removeAttribute("flashMessage");
        }
        if(session != null && session.getAttribute(MODO_SELECTIONS_KEY) != null )
        {
            Set<Integer> recipeSeenIds = Set.of();
            Object rawSelections = session.getAttribute(MODO_SELECTIONS_KEY);
            if (rawSelections instanceof Map<?, ?> rawMap) {
                Set<Integer> ids = new HashSet<>();
                for (Object key : rawMap.keySet()) {
                    if (key instanceof Integer recipeId) {
                        ids.add(recipeId);
                    }
                }
                recipeSeenIds = ids;
            }
            req.setAttribute("recipeSeenIds", recipeSeenIds);
        }

        List<RecipeSummaryDto> pendingRecipes = recipeDao.findByStatus(2);
        req.setAttribute("pendingRecipes", pendingRecipes);

        req.getRequestDispatcher("/WEB-INF/views/validate-recipes.jsp").forward(req, resp);
    }


    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);

        String[] selectedIdsParam = req.getParameterValues("selectedIds");
        String action = req.getParameter("action");

        if (selectedIdsParam != null && selectedIdsParam.length > 0 && action != null) {
            List<Integer> recipeIds = Arrays.stream(selectedIdsParam)
                    .map(Integer::parseInt)
                    .toList();

            boolean success = recipeDao.validateRecipes(recipeIds);

            if (success) {
                session.setAttribute("flashMessage", "Les recettes ont été publiées avec succès.");
            } else {
                session.setAttribute("flashMessage", "Une erreur est survenue lors de la publication des recettes.");
            }
        }

        resp.sendRedirect(req.getContextPath() + req.getServletPath());
    }
}