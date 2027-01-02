package be.lesdalton.webapp.servlets;

import be.lesdalton.exception.BackendException;
import be.lesdalton.exception.ErrorCode;
import be.lesdalton.models.Product;
import be.lesdalton.webapp.dao.ProductDao;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;

/**
 * Called in JavaScript (fetch) by the recipe form when an ingredient is missing from the list.
 * Protected by AuthFilter (see web.xml): only a logged-in user can add an ingredient.
 */
@WebServlet(urlPatterns = {"/recipes/products"})
public class AddProductServlet extends HttpServlet {

    @Inject
    private ProductDao productDao;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        Product product = new Product();
        product.setName(req.getParameter("name"));

        try {
            if (!product.save(productDao)) {
                writeError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "L'ingrédient n'a pas pu être ajouté.");
                return;
            }
            resp.setStatus(HttpServletResponse.SC_CREATED);
            objectMapper.writeValue(resp.getWriter(), product);
        } catch (BackendException e) {
            if (e.getErrorCode() == ErrorCode.INVALID_INPUT) {
                writeError(resp, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
            } else {
                writeError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "L'ingrédient n'a pas pu être ajouté.");
            }
        }
    }

    private void writeError(HttpServletResponse resp, int status, String message) throws IOException {
        resp.setStatus(status);
        objectMapper.writeValue(resp.getWriter(), Map.of("error", message));
    }
}
