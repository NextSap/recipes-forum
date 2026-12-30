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
import java.util.stream.Collectors;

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
                if (selection.invalidProducts() != null) {
                    selection.invalidProducts().stream()
                            .filter(Objects::nonNull)
                            .map(RecipeProduct::getOrderNumber)
                            .filter(order -> order != 0)
                            .forEach(selectedProductIds::add);
                }

                if (selection.invalidSteps() != null) {
                    selection.invalidSteps().stream()
                            .filter(Objects::nonNull)
                            .map(Step::getOrderNumber)
                            .filter(order -> order != 0)
                            .forEach(selectedStepIds::add);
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
        List<Integer> ingredientOrderNumber = parseIntList(req.getParameterValues("inValidIngredients"));
        List<Integer> stepOrderNumber = parseIntList(req.getParameterValues("inValidSteps"));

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
                if (rawMap.isEmpty()) {
                    session.removeAttribute(MODO_SELECTIONS_KEY);
                }
            }

            session.removeAttribute(SESSION_KEY);
            session.setAttribute("flashMessage", "Sélection effacée pour la recette " + recipe.getName());
            resp.sendRedirect(req.getContextPath() + "/modo/recipes");
            return;
        }

        if (ingredientOrderNumber.isEmpty() && stepOrderNumber.isEmpty()) {
            req.setAttribute("recipe", recipe);
            req.setAttribute("selectedProductIds", Set.of());
            req.setAttribute("selectedStepIds", Set.of());
            req.setAttribute("error", "Veuillez sélectionner les éléments à refuser");
            req.getRequestDispatcher(VIEW_PATH).forward(req, resp);
            return;
        }

        Set<Integer> ingredientSet = new HashSet<>(ingredientOrderNumber);
        Set<Integer> stepSet = new HashSet<>(stepOrderNumber);

        List<RecipeProduct> products = (recipe.getRecipeProducts() == null) ? List.of() :
                recipe.getRecipeProducts().stream()
                        .filter(Objects::nonNull)
                        .filter(p -> p.getOrderNumber() != 0 && ingredientSet.contains(p.getOrderNumber()))
                        .toList();

        List<Step> steps = (recipe.getSteps() == null) ? List.of() :
                recipe.getSteps().stream()
                        .filter(Objects::nonNull)
                        .filter(s -> s.getOrderNumber() != 0 && stepSet.contains(s.getOrderNumber()))
                        .toList();

        @SuppressWarnings("unchecked")
        Map<Integer, ModerationSelection> selections =
                (Map<Integer, ModerationSelection>) session.getAttribute(MODO_SELECTIONS_KEY);

        if (selections == null) {
            selections = new HashMap<>();
            session.setAttribute(MODO_SELECTIONS_KEY, selections);
        }

        selections.put(recipe.getId(), new ModerationSelection(products, steps));
        session.removeAttribute(SESSION_KEY);

        LOG.info("list {}", ingredientOrderNumber);
        resp.sendRedirect(req.getContextPath() + "/modo/recipes");
    }

    // function for the servlet
    private List<Integer> parseIntList(String[] list) {
        if (list == null) {
            return List.of();
        }
        return Arrays.stream(list)
                .filter(Objects::nonNull)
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