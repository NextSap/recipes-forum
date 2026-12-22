package be.lesdalton.webapp.servlets;

import be.lesdalton.models.Recipe;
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

@WebServlet("/recipe")
public class GetRecipeServlet extends HttpServlet {

    @Inject
    private RecipeDao recipeDao;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        int id;
        try {
            id = Integer.parseInt(req.getParameter("id"));
        } catch (NumberFormatException e) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        Recipe recipe = recipeDao.findById(id);
        if (recipe == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        boolean published = "PUBLISHED".equals(recipe.getStatus().getName());

        if (!published && !canSeeUnpublished(req, recipe)) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        if (published) {
            recipeDao.incrementViews(id);
        }

        req.setAttribute("recipe", recipe);
        req.getRequestDispatcher("/WEB-INF/views/view-recipe.jsp").forward(req, resp);
    }

    // Only the author or a moderator/admin can see an unpublished recipe
    private boolean canSeeUnpublished(HttpServletRequest req, Recipe recipe) {
        HttpSession session = req.getSession(false);
        if (session == null || !(session.getAttribute("currentUser") instanceof User user)) {
            return false;
        }
        return user.isAuthorized("MODO")
                || user.getEmail().equalsIgnoreCase(recipe.getUser().getEmail());
    }
}