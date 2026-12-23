package be.lesdalton.webapp.servlets;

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
import java.util.stream.IntStream;


@WebServlet("/modo/recipes/steps")
public class ValidateStepServlet extends HttpServlet {
    private static final Logger LOG = LoggerFactory.getLogger(ValidateStepServlet.class);
    private static final String VIEW_PATH = "/WEB-INF/views/validate-step.jsp";
    private static final String SESSION_KEY = "modo_recipe";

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

        req.setAttribute("recipe", recipe);
        req.getRequestDispatcher(VIEW_PATH).forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

        List<Integer> ingredientValues = parseIntList(req.getParameterValues("validatedIngredients"));
        List<Integer> stepValues = parseIntList(req.getParameterValues("validatedSteps"));

        HttpSession session = req.getSession(false);

        Recipe recipe = (session != null) ? (Recipe) session.getAttribute(SESSION_KEY) : null;

        if (recipe == null) {
            req.setAttribute("error", "Un problème est survenu 1");
            req.getRequestDispatcher(VIEW_PATH).forward(req, resp);
            return;
        }

        if (ingredientValues.isEmpty() && stepValues.isEmpty()) {
            req.setAttribute("recipe", recipe);
            req.setAttribute("error", "Veuillez sélectionner les éléments à refuser");
            req.getRequestDispatcher(VIEW_PATH).forward(req, resp);
            return;
        }
        List<RecipeProduct> products =  pickByIndices(recipe.getRecipeProducts(), ingredientValues);
        List<Step> steps =  pickByIndices(recipe.getSteps(), stepValues);

        boolean isRefused = recipe.refuseRecipeElements(products, steps, recipeDao);

        if(!isRefused)
        {
            req.setAttribute("recipe", recipe);
            req.setAttribute("error","Un problème est survenu 2");
            req.getRequestDispatcher(VIEW_PATH).forward(req, resp);
            return;
        }
        session.removeAttribute("modo_recipe");

        req.setAttribute("success","la recette a été refuser avec succès");
        req.getRequestDispatcher("/WEB-INF/views/validate-step.jsp").forward(req, resp);
    }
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
    private static <T> List<T> pickByIndices(List<T> source, List<Integer> indices) {
        if (source == null || source.isEmpty() || indices == null || indices.isEmpty()) {
            return List.of();
        }

        Set<Integer> validIndices = indices.stream()
                .filter(i -> i != null && i >= 0 && i < source.size())
                .collect(Collectors.toSet());

        return IntStream.range(0, source.size())
                .filter(validIndices::contains)
                .mapToObj(source::get)
                .toList();
    }
}
