package be.lesdalton.webapp.servlets;

import be.lesdalton.models.Recipe;
import be.lesdalton.webapp.dao.RecipeDao;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
@WebServlet("/modo/recipes/steps")
public class ValidateStepServlet extends HttpServlet {
    private static final Logger LOG = LoggerFactory.getLogger(ValidateStepServlet.class);

    @Inject
    private RecipeDao recipeDao;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String idParam = req.getParameter("id");

        if(idParam == null || idParam.isBlank())
        {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Identifiant de recette manquant");
            return;
        }

        int id = Integer.parseInt(idParam);
        LOG.info(idParam);
        Recipe recipe = recipeDao.findById(id);
        LOG.info(recipe.getName());
        req.setAttribute("recipe", recipe);
        req.getRequestDispatcher("/WEB-INF/views/validate-step.jsp").forward(req, resp);
    }
}
