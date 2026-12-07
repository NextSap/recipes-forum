package be.lesdatlon.api.resources;

import be.lesdalton.dto.requests.RecipeCreateRequestDto;
import be.lesdalton.mapper.RecipeMapper;
import be.lesdalton.models.*;
import be.lesdatlon.api.dao.RecipeDao;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.Map;

@Path("/recipe")
public class RecipeResource {

    @Inject
    private RecipeDao recipeDao;

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response addRecipe(RecipeCreateRequestDto recipeCreateRequestDto) {
        try {
            Recipe recipe = RecipeMapper.toEntity(recipeCreateRequestDto);
            boolean isSaved = recipeDao.save(recipe);

            if (isSaved) {
                return Response.status(Response.Status.CREATED)
                        .entity(Map.of("message", "Recipe successfully created", "id", recipe.getId()))
                        .build();
            }
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(Map.of("error", "Recipe couldn't be created"))
                    .build();

        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("error", e.getMessage()))
                    .build();
        }
    }
}