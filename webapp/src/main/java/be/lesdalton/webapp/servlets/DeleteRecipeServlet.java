package be.lesdalton.webapp.servlets;

import be.lesdalton.exception.BackendException;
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

@WebServlet("/recipes/delete")
public class DeleteRecipeServlet extends HttpServlet {

    @Inject
    private RecipeDao recipeDao;

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);

        String selectedIdParam = req.getParameter("id");
        String flashMessage = "Une erreur est survenue lors de la suppression de la recette.";

        if (selectedIdParam != null) {
            int recipeId = -1;
            try {
                recipeId = Integer.parseInt(selectedIdParam);
            } catch (NumberFormatException _) {
            }

            if (recipeId != -1) {
                try {
                    User auth_user = (User) session.getAttribute("currentUser");
                    Recipe recipe = Recipe.get(recipeDao, recipeId);
                    boolean success = recipeDao.delete(recipe, auth_user);

                    if (success)
                        flashMessage = "La recette a été supprimée avec succès.";

                } catch (BackendException _) {
                }
            }
        }

        if (session != null)
            session.setAttribute("flashMessage", flashMessage);

        resp.sendRedirect(req.getContextPath() + "/recipes/explore");
    }
}
