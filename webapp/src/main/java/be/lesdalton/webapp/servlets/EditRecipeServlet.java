package be.lesdalton.webapp.servlets;

import be.lesdalton.exception.BackendException;
import be.lesdalton.mapper.RecipeMapper;
import be.lesdalton.models.*;
import be.lesdalton.webapp.dao.ProductDao;
import be.lesdalton.webapp.dao.RecipeDao;
import be.lesdalton.webapp.dao.StockUnitDao;
import be.lesdalton.webapp.dao.TagDao;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

@WebServlet("/recipes/edit")
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024,
        maxFileSize = 1024 * 1024 * 5,
        maxRequestSize = 1024 * 1024 * 10
)
public class EditRecipeServlet extends HttpServlet {

    @Inject
    private RecipeDao recipeDao;

    @Inject
    private TagDao tagDao;

    @Inject
    private ProductDao productDao;

    @Inject
    private StockUnitDao stockUnitDao;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession();
        String idParam = req.getParameter("id");

        if (idParam == null || idParam.isBlank()) {
            resp.sendRedirect(req.getContextPath() + "/recipes/mine");
            return;
        }

        int recipeId;
        try {
            recipeId = Integer.parseInt(idParam);
        } catch (NumberFormatException e) {
            resp.sendRedirect(req.getContextPath() + "/recipes/mine");
            return;
        }

        if (session.getAttribute("flashError") != null) {
            req.setAttribute("flashError", session.getAttribute("flashError"));
            session.removeAttribute("flashError");
        }

        Recipe recipe = recipeDao.findById(recipeId);
        User user = (User) session.getAttribute("currentUser");
        if (recipe == null || !recipe.getUser().getEmail().equals(user.getEmail())) {
            session.setAttribute("flashError", "Recette introuvable.");
            resp.sendRedirect(req.getContextPath() + "/recipes/mine");
            return;
        }

        req.setAttribute("recipe", recipe);

        try {
            req.setAttribute("tags", Tag.findAll(tagDao));
            req.setAttribute("products", Product.findAll(productDao));
            req.setAttribute("stockUnits", StockUnit.findAll(stockUnitDao));
        } catch (BackendException e) {
            System.err.println("CreateRecipeServlet.doGet : " + e.getMessage());
            if (req.getAttribute("flashError") == null) {
                req.setAttribute("flashError", "Impossible de charger les données du formulaire.");
            }
        }

        req.getRequestDispatcher("/WEB-INF/views/edit-recipe.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession();
        req.setCharacterEncoding("UTF-8");

        int recipeId = Integer.parseInt(req.getParameter("recipeId"));
        String title = req.getParameter("title");
        String description = req.getParameter("description");
        int statusId = Integer.parseInt(req.getParameter("statusId"));

        User currentUser = (User) session.getAttribute("currentUser");

        Part photoPart = req.getPart("photo");
        byte[] photo = null;
        if (photoPart != null && photoPart.getSize() > 0) {
            try (InputStream is = photoPart.getInputStream()) {
                photo = is.readAllBytes();
            }
        }

        String[] tagsParams = req.getParameterValues("tags");
        String[] productIds = req.getParameterValues("productIds[]");
        String[] quantities = req.getParameterValues("quantities[]");
        String[] unitIds = req.getParameterValues("unitIds[]");
        String[] instructions = req.getParameterValues("steps[]");

        try {
            Recipe recipe = RecipeMapper.toEntity(recipeId, title, description, statusId, currentUser, photo, tagsParams, productIds, quantities, unitIds, instructions);
            User auth_user = (User) session.getAttribute("currentUser");

            boolean updated = recipe.update(recipeDao, auth_user);
            if (updated) {
                session.setAttribute("flashSuccess", "Recette mise à jour avec succès.");
                resp.sendRedirect(req.getContextPath() + "/recipes/mine");
                return;
            }
        } catch (BackendException e) {
        }

        session.setAttribute("flashError", "Impossible de modifier cette recette.");
        resp.sendRedirect(req.getContextPath() + "/recipes/edit?id=" + recipeId);
    }
}