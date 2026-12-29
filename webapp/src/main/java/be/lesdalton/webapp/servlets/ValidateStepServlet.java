package be.lesdalton.webapp.servlets;

import be.lesdalton.models.ModerationSelection;
import be.lesdalton.models.Recipe;
import be.lesdalton.models.RecipeProduct;
import be.lesdalton.models.Step;
import be.lesdalton.webapp.dao.RecipeDao;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.*;



@WebServlet("/modo/recipes/steps")
public class ValidateStepServlet extends HttpServlet {
    private static final Logger LOG = LoggerFactory.getLogger(ValidateStepServlet.class);
    private static final String VIEW_PATH = "/WEB-INF/views/validate-step.jsp";
    private static final String SESSION_KEY = "modo_recipe";
    private static final String MODO_SELECTIONS_KEY = "modo_selections";

    @Inject
    private RecipeDao recipeDao;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String idParam = req.getParameter("id");
        if (idParam == null || idParam.isBlank()) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Identifiant de recette manquant");
            return;
        }

        int id;
        try {
            id = Integer.parseInt(idParam.trim());
        } catch (NumberFormatException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Identifiant de recette invalide");
            return;
        }

        Recipe recipe = recipeDao.findById(id);
        if (recipe == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Recette introuvable");
            return;
        }

        LOG.info("Recette chargée : id={}, nom={}", id, recipe.getName());

        HttpSession session = req.getSession(true);
        session.setAttribute(SESSION_KEY, recipe);

        Set<Integer> selectedProductIds = new HashSet<>();
        Set<Integer> selectedStepIds = new HashSet<>();

        Object rawSelections = session.getAttribute(MODO_SELECTIONS_KEY);
        if (rawSelections instanceof Map<?, ?> rawMap) {
            Object rawSelection = rawMap.get(id);
            if (rawSelection instanceof ModerationSelection selection) {
                Map<Integer, RecipeProduct> invalidProducts = selection.invalidProducts();
                if (invalidProducts != null) {
                    selectedProductIds.addAll(invalidProducts.keySet());
                }

                Map<Integer, Step> invalidSteps = selection.invalidSteps();
                if (invalidSteps != null) {
                    selectedStepIds.addAll(invalidSteps.keySet());
                }
            }
        }

        req.setAttribute("recipe", recipe);
        req.setAttribute("selectedProductIds", selectedProductIds);
        req.setAttribute("selectedStepIds", selectedStepIds);
        req.getRequestDispatcher(VIEW_PATH).forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

        String action = req.getParameter("action");
        List<Integer> ingredientValues = parseIntList(req.getParameterValues("inValidIngredients"));
        List<Integer> stepValues = parseIntList(req.getParameterValues("inValidSteps"));

        HttpSession session = req.getSession(false);
        Recipe recipe = (session != null) ? (Recipe) session.getAttribute(SESSION_KEY) : null;

        if (recipe == null) {
            LOG.error("La recette en session vaut null");
            req.setAttribute("error", "Un problème est survenu");
            req.getRequestDispatcher(VIEW_PATH).forward(req, resp);
            return;
        }
        if ("clear".equals(action)) {
            Object rawSelections = session.getAttribute(MODO_SELECTIONS_KEY);
            if (rawSelections instanceof Map<?, ?> rawMap) {
                rawMap.remove(recipe.getId());
            }

            session.removeAttribute(SESSION_KEY);
            session.setAttribute("modo_flash_success", "Sélection effacée pour la recette #" + recipe.getId());
            resp.sendRedirect(req.getContextPath() + "/modo/recipes");
            return;
        }

        if (ingredientValues.isEmpty() && stepValues.isEmpty()) {
            req.setAttribute("recipe", recipe);
            req.setAttribute("error", "Veuillez sélectionner les éléments à refuser");
            req.getRequestDispatcher(VIEW_PATH).forward(req, resp);
            return;
        }

        Map<Integer, RecipeProduct> products = recipe.pickProductMapByIndices(ingredientValues);
        Map<Integer, Step> steps = recipe.pickStepMapByIndices(stepValues);


        @SuppressWarnings("unchecked")
        Map<Integer, ModerationSelection> selections =
                (Map<Integer, ModerationSelection>) session.getAttribute(MODO_SELECTIONS_KEY);

        if (selections == null) {
            selections = new HashMap<Integer, ModerationSelection>();
            session.setAttribute(MODO_SELECTIONS_KEY, selections);
        }

        selections.put(recipe.getId(), new ModerationSelection( products, steps));
        session.removeAttribute(SESSION_KEY);

        resp.sendRedirect(req.getContextPath() + "/modo/recipes");
    }

    // function for the servlet


    private List<Integer> parseIntList(String[] list)
    {
        return (list == null)
                ? List.of()
                : Arrays.stream(list)
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(v -> {
                    try {
                        return Integer.valueOf(v);
                    } catch (NumberFormatException e) {
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                .toList();
    }
}
