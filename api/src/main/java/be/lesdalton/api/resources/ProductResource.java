package be.lesdalton.api.resources;

import be.lesdalton.api.dao.ProductDao;
import be.lesdalton.exception.BackendException;
import be.lesdalton.models.Product;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

@Path("/product")
@Produces(MediaType.APPLICATION_JSON)
public class ProductResource {

    @Inject
    private ProductDao productDao;

    @GET
    public Response getAllProducts() throws BackendException {
        List<Product> products = Product.findAll(productDao);
        return Response.ok(products).build();
    }
}