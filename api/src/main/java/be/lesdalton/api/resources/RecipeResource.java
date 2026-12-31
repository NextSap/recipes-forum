package be.lesdalton.api.resources;

import be.lesdalton.dto.RecipeCreateRequestDto;
import be.lesdalton.dto.RecipePageDto;
import be.lesdalton.dto.RecipeSummaryDto;
import be.lesdalton.exception.BackendException;
import be.lesdalton.mapper.RecipeMapper;
import be.lesdalton.models.*;
import be.lesdalton.api.dao.RecipeDao;
import be.lesdalton.models.RecipeSearchCriteria;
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
    @Path("/validate")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response validateRecipes(List<Integer> recipeIds) throws BackendException {
        if (recipeIds == null || recipeIds.isEmpty())
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("error", "recipeIds is null or empty"))
                    .build();

        String moderatorEmail = "julien@modo.be"; // TODO get moderatorEmail from api key or jwt and use all the object
        // TODO need to verifiy the status first.

        boolean success = recipeDao.validateRecipes(recipeIds, moderatorEmail);
        if (success)
            return Response.status(Response.Status.OK).build();

        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(Map.of("error", "Unexpected error while validating recipes"))
                .build();
    }

    @PUT
    @Path("/reject")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response rejectRecipe(List<Integer> recipeIds) throws BackendException {
        if (recipeIds == null || recipeIds.isEmpty())
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("error", "recipeIds is null or empty"))
                    .build();

        String moderatorEmail = "julien@modo.be"; // TODO get moderatorEmail from api key or jwt

        // not the moderator that refuse the recipe ?
        boolean success = recipeDao.rejectRecipes(recipeIds, moderatorEmail);
        if (success)
            return Response.status(Response.Status.OK).build();

        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(Map.of("error", "Unexpected error while validating recipes"))
                .build();
    }

    @PUT
    @Path("/rejectPartial")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response rejectPartialRecipe(Map<Integer, ModerationSelection> selection) throws BackendException {
        if (selection == null || selection.isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("error", "Map is null or empty"))
                    .build();
        }

        String moderatorEmail = "julien@modo.be"; // TODO get moderatorEmail from API key or JWT

        boolean success = recipeDao.rejectPartialRecipes(selection, moderatorEmail);
        if (!success) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(Map.of("error", "Unexpected error while rejecting partial recipes"))
                    .build();
        }

        return Response.status(Response.Status.OK).build();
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

    @GET
    @Path("/find")
    @Produces(MediaType.APPLICATION_JSON)
    public Response findRecipes(
            @QueryParam("keyword") String keyword,
            @QueryParam("ingredient") List<String> ingredients,
            @QueryParam("tagId") List<Integer> tagIds,
            @QueryParam("author") String author,
            @QueryParam("fullText") String fullText,
            @QueryParam("publishedFrom") String publishedFrom,
            @QueryParam("status") String status,
            @QueryParam("sortBy") @DefaultValue("DATE") String sortBy,
            @QueryParam("sortDir") @DefaultValue("DESC") String sortDir,
            @QueryParam("page") @DefaultValue("1") int page,
            @QueryParam("requesterEmail") String requesterEmail) {
        try {
            // TODO: use the api key to find the requester email when it will be implemented

            RecipeSearchCriteria criteria = RecipeSearchCriteria.newBuilder()
                    .keyword(keyword)
                    .ingredients(ingredients)
                    .tagIds(tagIds)
                    .author(author)
                    .fullText(fullText)
                    .publishedFrom(publishedFrom)
                    .status(status)
                    .sortBy(sortBy)
                    .sortDir(sortDir)
                    .page(page)
                    .build();

            RecipePage recipePage = Recipe.findRecipes(recipeDao, criteria, requesterEmail);
            return Response.ok(recipePage).build();

        } catch (Exception e) {
            // TODO: System of exception
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(Map.of("error", "Internal server error"))
                    .build();
        }
    }
}