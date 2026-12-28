package be.lesdalton.api.resources;

import be.lesdalton.api.dao.ProductDao;
import be.lesdalton.exception.BackendException;
import be.lesdalton.models.Product;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;
import java.util.Map;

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

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response addProduct(Product product) throws BackendException {
        if (product == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("error", "Le nom de l'ingrédient est obligatoire."))
                    .build();
        }

        if (!product.save(productDao)) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(Map.of("error", "L'ingrédient n'a pas pu être ajouté."))
                    .build();
        }

        return Response.status(Response.Status.CREATED)
                .entity(product)
                .build();
    }
}
