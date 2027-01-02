package be.lesdalton.webapp.servlets;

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
import java.util.Collections;

@WebServlet("/recipes/askValidation")
public class AskForValidationServlet extends HttpServlet {
    @Inject
    private RecipeDao recipeDao;

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);

        String selectedIdParam = req.getParameter("id");
        String flashMessage = "Une erreur est survenue lors de la demande de validation de la recette.";

        if (selectedIdParam != null) {
            int recipeId = -1;
            try {
                recipeId = Integer.parseInt(selectedIdParam);
            } catch (NumberFormatException _) {
            }

            if (recipeId != -1) {
                User auth_user = (User) session.getAttribute("currentUser");

                boolean success = recipeDao.updateStatus(Collections.singletonList(recipeId), 2, auth_user); // 2 = TO_VALIDATE

                if (success)
                    flashMessage = "La demande de validation de la recette a été envoyée avec succès.";
            }
        }

        if (session != null)
            session.setAttribute("flashMessage", flashMessage);

        resp.sendRedirect(req.getContextPath() + "/recipes/mine?status=TO_VALIDATE");
    }
}
