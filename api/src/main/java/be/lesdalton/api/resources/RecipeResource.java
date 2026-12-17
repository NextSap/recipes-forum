package be.lesdalton.api.resources;

import be.lesdalton.dto.RecipeCreateRequestDto;
import be.lesdalton.dto.RecipePageDto;
import be.lesdalton.dto.RecipeSummaryDto;
import be.lesdalton.exception.BackendException;
import be.lesdalton.mapper.RecipeMapper;
import be.lesdalton.models.*;
import be.lesdalton.api.dao.RecipeDao;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;
import java.util.Map;

@Path("/recipe")
public class RecipeResource {

    @Inject
    private RecipeDao recipeDao;

    @GET
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getRecipeById(@PathParam("id") int recipeId) throws BackendException {
        Recipe recipe = Recipe.get(recipeDao, recipeId);

        if (recipe == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(Map.of("error", "Recette introuvable."))
                    .build();
        }

        return Response.ok(recipe).build();
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getRecipes(@QueryParam("status") Integer statusId) {
        try {
            List<Recipe> recipes = (statusId != null)
                    ? recipeDao.findByStatus(statusId)
                    : recipeDao.findAll();

            List<RecipeSummaryDto> recipeSummaryDtoList = RecipeMapper.toRecipeSummaryDtoList(recipes);

            return Response.ok(recipeSummaryDtoList).build();
        } catch (Exception e) {
            System.err.println("RecipeResource.getRecipes - Error : " + e.getMessage());
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(Map.of("error", "Unexpected error while retrieving recipes"))
                    .build();
        }
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response addRecipe(RecipeCreateRequestDto recipeCreateRequestDto) {
        try {
            Recipe recipe = RecipeMapper.toEntity(recipeCreateRequestDto);
            boolean isSaved = recipe.save(recipeDao);

            if (isSaved) {
                return Response.status(Response.Status.CREATED)
                        .entity(Map.of("message", "Recipe successfully created", "id", recipe.getId()))
                        .build();
            }
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(Map.of("error", "Recipe couldn't be created"))
                    .build();

        } catch (IllegalArgumentException e) {
            String message = e.getMessage() != null ? e.getMessage() : "Invalid recipe payload";
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("error", message))
                    .build();
        } catch (Exception e) {
            System.err.println("RecipeResource.addRecipe - Error : " + e.getMessage());
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(Map.of("error", "Unexpected error while creating recipe"))
                    .build();
        }
    }

    @GET
    @Path("/published")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getPublishedRecipes(@QueryParam("page") @DefaultValue("1") int page,
                                        @QueryParam("size") @DefaultValue("12") int size) {
        try {
            Pagination pagination = new Pagination(size, page);

            RecipePageDto dto = recipeDao.findPublished(pagination.getPage(), pagination.getSize());

            if (dto != null) {
                return Response.ok(dto).build();
            }
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(Map.of("error", "Unexpected error while fetching recipes"))
                    .build();

        } catch (IllegalArgumentException e) {
            String message = e.getMessage() != null ? e.getMessage() : "Invalid page or size";
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("error", message))
                    .build();

        }
    }

    @PUT
    @Path("/{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response updateRecipe(@PathParam("id") int recipeId, Recipe recipe) throws BackendException {
        recipe.setId(recipeId);

        boolean updated = recipe.save(recipeDao);

        if (updated) {
            return Response.ok(Map.of(
                    "message", "Recette mise à jour avec succès",
                    "id", recipeId
            )).build();
        } else {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(Map.of("error", "Recette introuvable ou vous n'êtes pas autorisé à la modifier."))
                    .build();
        }
    }
}