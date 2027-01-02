package be.lesdalton.api.resources;

import be.lesdalton.dto.RecipeCreateRequestDto;
import be.lesdalton.dto.RecipePageDto;
import be.lesdalton.dto.RecipeSummaryDto;
import be.lesdalton.dto.UpdateStatusRequestDto;
import be.lesdalton.enums.ScopeEnum;
import be.lesdalton.exception.BackendException;
import be.lesdalton.exception.ErrorCode;
import be.lesdalton.mapper.RecipeMapper;
import be.lesdalton.models.*;
import be.lesdalton.api.dao.RecipeDao;
import be.lesdalton.models.RecipeSearchCriteria;
import filter.AuthContextResolver;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;
import java.util.Map;

@Path("/recipe")
public class RecipeResource {

    @Inject
    private RecipeDao recipeDao;
    @Inject
    private AuthContextResolver verifyToken;

    private static final String TOKEN = "X-Auth-Token";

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
    public Response getRecipes(@QueryParam("status") Integer statusId,@HeaderParam(TOKEN) String headers ) {
        try {
            String email = verifyToken.resolveRequesterEmail(headers);
            List<Recipe> recipes = (statusId != null)
                    ? recipeDao.findByStatus(statusId, email)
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
    public Response addRecipe(RecipeCreateRequestDto recipeCreateRequestDto, @HeaderParam(TOKEN) String headers) {

        try {
            String email = verifyToken.resolveRequesterEmail(headers);
            if (recipeCreateRequestDto != null)
                recipeCreateRequestDto.setUserEmail(email);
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

        } catch (BackendException e) {
            if (e.getErrorCode() == ErrorCode.UNAUTHORIZED) {
                return Response.status(Response.Status.UNAUTHORIZED)
                        .entity(Map.of("error", e.getMessage()))
                        .build();
            }
            if (e.getErrorCode() == ErrorCode.FORBIDDEN_OPERATION) {
                return Response.status(Response.Status.FORBIDDEN)
                        .entity(Map.of("error", e.getMessage()))
                        .build();
            }
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("error", e.getMessage()))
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
    @Path("/updateStatus")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response updateStatus(UpdateStatusRequestDto dto, @HeaderParam(TOKEN) String headers) throws BackendException {
        String email = verifyToken.resolveRequesterEmail(headers);
        if (dto.recipeIdList() == null || dto.recipeIdList().isEmpty())
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("error", "recipeIds is null or empty"))
                    .build();

        boolean success = recipeDao.updateStatus(dto.recipeIdList(), email, dto.statusId());
        if (success)
            return Response.status(Response.Status.OK).build();

        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(Map.of("error", "Unexpected error while validating recipes"))
                .build();
    }

    // MERGE: conservé depuis feature
    @PUT
    @Path("/rejectPartial")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response rejectPartialRecipe(Map<Integer, ModerationSelection> selection, @HeaderParam(TOKEN) String headers) throws BackendException {
        if (selection == null || selection.isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("error", "Map is null or empty"))
                    .build();
        }

        // MERGE: résolution du modérateur via le token comme sur les autres endpoints
        String moderatorEmail = verifyToken.resolveRequesterEmail(headers);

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
    public Response updateRecipe(@PathParam("id") int recipeId, Recipe recipe, @HeaderParam(TOKEN) String headers) throws BackendException {
        recipe.setId(recipeId);
        String email = verifyToken.resolveRequesterEmail(headers);
        if (!email.equals(recipe.getUser().getEmail())) {
            return Response.status(Response.Status.FORBIDDEN)
                    .entity(Map.of("error", "vous n'êtes pas autorisé à modifier la recette."))
                    .build();
        }

        boolean updated = recipe.save(recipeDao);

        if (updated) {
            return Response.ok(Map.of(
                    "message", "Recette mise à jour avec succès",
                    "id", recipeId
            )).build();
        } else {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(Map.of("error", "Recette introuvable."))
                    .build();
        }
    }

    @GET
    @Path("/explore")
    @Produces(MediaType.APPLICATION_JSON)
    public Response findRecipes(
            @HeaderParam("api-key") String apiKey,
            @QueryParam("scope") @DefaultValue("PUBLIC") String scope,
            @QueryParam("keyword") String keyword,
            @QueryParam("ingredient") List<String> ingredients,
            @QueryParam("tagId") List<Integer> tagIds,
            @QueryParam("author") String author,
            @QueryParam("fullText") String fullText,
            @QueryParam("publishedFrom") String publishedFrom,
            @QueryParam("status") String status,
            @QueryParam("sortBy") String sortBy,
            @QueryParam("sortDir") String sortDir,
            @QueryParam("page") @DefaultValue("1") int page) {
        try {
            ScopeEnum scopeEnum = ScopeEnum.fromString(scope);

            String requesterEmail = null;
            if (scopeEnum != ScopeEnum.PUBLIC) {
                // TODO: Replace by real email from the api key when it will be implemented
                requesterEmail = "jean@test.be";
                // requesterEmail = recipeDao.findEmailByApiKey(apiKey);
                if (requesterEmail == null) {
                    return error(Response.Status.UNAUTHORIZED, "Clé d'API absente ou invalide.");
                }
            }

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

            RecipePage result = Recipe.findRecipes(recipeDao, criteria, scopeEnum, requesterEmail);
            return Response.ok(result).build();

        } catch (IllegalArgumentException e) {
            return error(Response.Status.BAD_REQUEST, e.getMessage() != null ? e.getMessage() : "Paramètre invalide.");
        } catch (Exception e) {
            System.err.println("RecipeResource.findRecipes - " + e.getMessage());
            return error(Response.Status.INTERNAL_SERVER_ERROR, "Erreur interne lors de la recherche des recettes.");
        }
    }

    private Response error(Response.Status status, String message) {
        return Response.status(status).entity(Map.of("error", message)).build();
    }

    @POST
    @Path("/{id}/views")
    @Produces(MediaType.APPLICATION_JSON)
    public Response incrementViews(@PathParam("id") int recipeId) throws BackendException {
        Recipe recipe = Recipe.get(recipeDao, recipeId);

        if (recipe == null || !recipe.incrementViews(recipeDao)) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(Map.of("error", "Recette introuvable ou non publiée."))
                    .build();
        }

        return Response.ok(Map.of("views", recipe.getViewsCount()))
                .build();
    }

    @DELETE
    @Path("/{id}")
    public Response deleteRecipe(@PathParam("id") int recipeId, @HeaderParam(TOKEN) String headers) throws BackendException {

        Recipe recipe = Recipe.get(recipeDao, recipeId);
        String email = verifyToken.resolveRequesterEmail(headers);

        if (recipe == null || !recipe.getUser().getEmail().equals(email))
            return Response.status(Response.Status.NOT_FOUND).entity(Map.of("error", "Recette introuvable.")).build();

        boolean success = recipe.delete(recipeDao);
        if (success)
            return Response.ok().build();

        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(Map.of("error", "Erreur interne lors de la suppression de la recette."))
                .build();
    }
}