package be.lesdalton.webapp.servlets;

import be.lesdalton.dto.RecipeSummaryDto;
import be.lesdalton.webapp.dao.RecipeDao;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

@WebServlet("/modo/recipes/validate")
public class ValidateRecipesServlet extends HttpServlet {

    private RecipeDao recipeDao;

    @Override
    public void init(ServletConfig config) {
        recipeDao = new RecipeDao();
    }

//    @Override
//    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
//        List<RecipeSummaryDto> pendingRecipes = recipeDao.findByStatus(2);
//        req.setAttribute("pendingRecipes", pendingRecipes);
//
//        req.getRequestDispatcher("/WEB-INF/views/validate-recipes.jsp").forward(req, resp);
//    }
}