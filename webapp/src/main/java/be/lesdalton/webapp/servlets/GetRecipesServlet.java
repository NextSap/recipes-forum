package be.lesdalton.webapp.servlets;

import be.lesdalton.dto.RecipePageDto;
import be.lesdalton.webapp.dao.RecipeDao;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet(urlPatterns = {"/recipes"})
public class GetRecipesServlet extends HttpServlet {

    @Inject
    private RecipeDao recipeDao;

//    @Override
//    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
//        int page = 1;
//        int size = 12;
//
//        try {
//            page = Integer.parseInt(req.getParameter("page"));
//        } catch (NumberFormatException e) {
//            // Default value
//        }
//
//        try {
//            size = Integer.parseInt(req.getParameter("size"));
//        } catch (NumberFormatException e) {
//            // Default value
//        }
//
//        try {
//            RecipePageDto recipePage = recipeDao.findPublished(page, size);
//            req.setAttribute("recipePage", recipePage);
//        } catch (Exception e) {
//            e.printStackTrace();
//            req.setAttribute("error", "Impossible to load reciep now");
//        }
//
//        req.getRequestDispatcher("/WEB-INF/views/view-all-recipe.jsp").forward(req, resp);
//    }
}
