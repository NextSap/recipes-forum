package be.lesdatlon.webapp.servlets;

import be.lesdalton.dto.requests.RecipeCreateRequestDto;
import be.lesdalton.dto.requests.RecipeProductDto;
import be.lesdalton.dto.requests.StepDto;
import be.lesdalton.models.Product;
import be.lesdalton.models.StockUnit;
import be.lesdalton.models.Tag;
import be.lesdatlon.webapp.dao.RecipeDao;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@WebServlet(urlPatterns = {"/recipes/create"})
public class CreateRecipeServlet extends HttpServlet {

    private RecipeDao recipeDao;

    @Override
    public void init(ServletConfig config) {
        recipeDao = new RecipeDao();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // TODO: Replace hard coded tags, products and stockUnits lists by call api when implemented
        List<Tag> tags = getMockTags();
        List<Product> products = getMockProducts();
        List<StockUnit> stockUnits = getMockStockUnits();

        req.setAttribute("tags", tags);
        req.setAttribute("products", products);
        req.setAttribute("stockUnits", stockUnits);

        req.getRequestDispatcher("/WEB-INF/views/create-recipe.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession();

        String title = req.getParameter("title");
        String description = req.getParameter("description");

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

        RecipeCreateRequestDto dto = new RecipeCreateRequestDto(
                title,
                description,
                null, // TODO: photo
                "gemini@user.com", // TODO: get from session
                tagIds,
                products,
                steps
        );
        session.setAttribute("draftRecipe", dto);

        boolean success = recipeDao.save(dto);
        if (success) {
            session.removeAttribute("draftRecipe");
            resp.sendRedirect("/WEB-INF/views/my-recipes.jsp");
        } else {
            req.setAttribute("error", "Erreur lors de la création de la recette.");
            req.getRequestDispatcher("/WEB-INF/views/create-recipe.jsp").forward(req, resp);
        }
    }

    // Temporary method, will be replaced by call api when implemented
    private List<Tag> getMockTags() {
        return List.of(
                new Tag(1, "ENTREE"),
                new Tag(2, "PLAT"),
                new Tag(3, "DESSERT")
        );
    }

    // Temporary method, will be replaced by call api when implemented
    private List<Product> getMockProducts() {
        return List.of(
                new Product(1, "Pain"),
                new Product(2, "Soupe"),
                new Product(3, "Lait"),
                new Product(4, "Carotte"),
                new Product(5, "Courgette")
        );
    }

    // Temporary method, will be replaced by call api when implemented
    private List<StockUnit> getMockStockUnits() {
        return List.of(
                new StockUnit(1, "g"),
                new StockUnit(2, "kg"),
                new StockUnit(3, "cl"),
                new StockUnit(4, "ml"),
                new StockUnit(5, "l")
        );
    }
}