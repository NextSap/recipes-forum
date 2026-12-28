package be.lesdalton.webapp.servlets;

import be.lesdalton.dto.RecipeCreateRequestDto;
import be.lesdalton.dto.RecipeProductDto;
import be.lesdalton.dto.StepDto;
import be.lesdalton.exception.BackendException;
import be.lesdalton.models.Product;
import be.lesdalton.models.StockUnit;
import be.lesdalton.models.Tag;
import be.lesdalton.models.User;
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
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;

@WebServlet(urlPatterns = {"/recipes/create"})
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024,      // 1 Mo
        maxFileSize = 1024 * 1024 * 5,        // 5 Mo max (photo)
        maxRequestSize = 1024 * 1024 * 10     // 10 Mo max (request)
)
public class CreateRecipeServlet extends HttpServlet {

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

        if (session.getAttribute("error") != null) {
            req.setAttribute("error", session.getAttribute("error"));
            session.removeAttribute("error");
        }

        try {
            req.setAttribute("tags", Tag.findAll(tagDao));
            req.setAttribute("products", Product.findAll(productDao));
            req.setAttribute("stockUnits", StockUnit.findAll(stockUnitDao));
        } catch (BackendException e) {
            System.err.println("CreateRecipeServlet.doGet : " + e.getMessage());
            if (req.getAttribute("error") == null) {
                req.setAttribute("error", "Impossible de charger les données du formulaire.");
            }
        }

        req.getRequestDispatcher("/WEB-INF/views/create-recipe.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession();

        String title = req.getParameter("title");
        String description = req.getParameter("description");

        // Photo
        String photoBase64 = null;
        Part photoPart = req.getPart("photo");

        if (photoPart != null && photoPart.getSize() > 0) {
            try (InputStream is = photoPart.getInputStream()) {
                byte[] imageBytes = is.readAllBytes();
                photoBase64 = Base64.getEncoder().encodeToString(imageBytes);
            }
        } else if (session.getAttribute("draftRecipe") != null) {
            photoBase64 = ((RecipeCreateRequestDto) session.getAttribute("draftRecipe")).getPhotoBase64();
        }

        // Tags
        String[] tagParams = req.getParameterValues("tags");
        List<Integer> tagIds = tagParams != null
                ? Arrays.stream(tagParams).map(Integer::valueOf).toList()
                : List.of();

        // RecipeProducts
        String[] prodIds = req.getParameterValues("productIds[]");
        String[] quantities = req.getParameterValues("quantities[]");
        String[] unitIds = req.getParameterValues("unitIds[]");
        List<RecipeProductDto> products = new ArrayList<>();
        if (prodIds != null) {
            for (int i = 0; i < prodIds.length; i++) {
                if (!prodIds[i].isBlank()) {
                    products.add(new RecipeProductDto(
                            Integer.parseInt(prodIds[i]),
                            Double.parseDouble(quantities[i]),
                            Integer.parseInt(unitIds[i])
                    ));
                }
            }
        }

        // Steps
        String[] instructions = req.getParameterValues("steps[]");
        List<StepDto> steps = new ArrayList<>();
        if (instructions != null) {
            for (int i = 0; i < instructions.length; i++) {
                steps.add(new StepDto(i + 1, instructions[i]));
            }
        }

        User user = (User) session.getAttribute("currentUser");

        RecipeCreateRequestDto dto = new RecipeCreateRequestDto(
                title,
                description,
                photoBase64,
                user.getEmail(),
                tagIds,
                products,
                steps
        );
        session.setAttribute("draftRecipe", dto);

        boolean success = recipeDao.save(dto);
        if (success) {
            session.removeAttribute("draftRecipe");
            resp.sendRedirect(req.getContextPath() + "/recipes/mine");
        } else {
            session.setAttribute("error", "Erreur lors de la création de la recette.");
            resp.sendRedirect(req.getContextPath() + req.getServletPath());
        }
    }
}