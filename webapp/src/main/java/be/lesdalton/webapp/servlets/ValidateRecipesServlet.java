package be.lesdalton.webapp.servlets;

import be.lesdalton.dto.RecipeSummaryDto;
import be.lesdalton.models.ModerationSelection;
import be.lesdalton.models.User;
import be.lesdalton.webapp.dao.RecipeDao;
import jakarta.inject.Inject;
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
        if(session != null) {
            if (session.getAttribute("flashMessage") != null) {
                req.setAttribute("flashMessage", session.getAttribute("flashMessage"));
                session.removeAttribute("flashMessage");
            }
            if (session.getAttribute("success") != null) {
                req.setAttribute("success", session.getAttribute("success"));
                session.removeAttribute("success");
            }
            if (session.getAttribute(MODO_SELECTIONS_KEY) != null) {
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
        }

        List<RecipeSummaryDto> pendingRecipes = recipeDao.findByStatus(2);
        req.setAttribute("pendingRecipes", pendingRecipes);

        req.getRequestDispatcher("/WEB-INF/views/validate-recipes.jsp").forward(req, resp);
    }


    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session == null) {
            resp.sendRedirect(req.getContextPath() + req.getServletPath());
            return;
        }

        String action = req.getParameter("action");
        String [] selectedIds = req.getParameterValues("selectedIds");

        List<Integer> recipeIds = Arrays.stream(selectedIds)
                .map(Integer::parseInt)
                .toList();


        @SuppressWarnings("unchecked")
        Map<Integer, ModerationSelection> selections =
                (Map<Integer, ModerationSelection>) session.getAttribute(MODO_SELECTIONS_KEY);

        if (recipeIds.isEmpty()) {
            session.setAttribute("flashMessage", "Aucune recette sélectionnée.");
            resp.sendRedirect(req.getContextPath() + req.getServletPath());
            return;
        }
        User authUser = (User) session.getAttribute("currentUser");

        if ("publish".equals(action)) {
            //test if selected recipe has partial selection
            boolean hasPartialForSelected = selections != null
                    && recipeIds.stream().anyMatch(selections::containsKey);

            if (hasPartialForSelected) {
                // if partial selection => no publish
                session.setAttribute("flashMessage",
                        "Publication impossible : certaines recettes ont des sélections partielles.");
                resp.sendRedirect(req.getContextPath() + req.getServletPath());
                return;
            }
                // else publish recipe
            boolean success = recipeDao.updateStatus(recipeIds, 3, authUser);

            if(success)
                session.setAttribute("success","Les recettes ont été publiées avec succès.");
            else
                session.setAttribute("flashMessage","Une erreur est survenue lors de la publication des recettes.");

        } else if ("reject".equals(action)) {
            List<Integer> fullRejectIds = new ArrayList<>();

            for (Integer id : recipeIds) {
                if (selections == null || !selections.containsKey(id)) {
                    // object that contain the recipe ID full rejected
                    fullRejectIds.add(id);
                }
            }
            if (selections != null && !selections.isEmpty()){
                // partial reject : only  product/step in selections.get(id)
                boolean isRejected = recipeDao.rejectPartialRecipes(selections);
                if(isRejected)
                    session.setAttribute("success", "Les recettes avec selection ont été refusée avec succès.");
                else
                    session.setAttribute("flashMessage", "erreur pendant la rejection avec selection");
            }
            if(!fullRejectIds.isEmpty())
            {
                // global reject : only fullRejectIds
                boolean isRejected = recipeDao.updateStatus(fullRejectIds,4, authUser);
                if(isRejected)
                    session.setAttribute("success", "Les recettes ont été refusée avec succès.");
                else
                    session.setAttribute("flashMessage","Une erreur est survenue lors de la rejection des recettes.");
            }

            if (selections != null) {
                // cleaning
                recipeIds.forEach(selections.keySet()::remove);
                if (selections.isEmpty()) {
                    session.removeAttribute(MODO_SELECTIONS_KEY);
                }
            }
        }

        resp.sendRedirect(req.getContextPath() + req.getServletPath());
    }
}