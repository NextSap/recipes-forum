package be.lesdalton.api.resources;

import be.lesdalton.dto.RecipeCreateRequestDto;
import be.lesdalton.mapper.RecipeMapper;
import be.lesdalton.models.*;
import be.lesdalton.api.dao.RecipeDao;
import be.lesdalton.search.RecipeSearchCriteria;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;
import java.time.LocalDate;
import java.util.Map;

@Path("/recipe")
public class RecipeResource {

    @Inject
    private RecipeDao recipeDao;
//
//    @GET
//    @Produces(MediaType.APPLICATION_JSON)
//    public Response getRecipes(@QueryParam("status") Integer statusId) {
//        try {
//            List<Recipe> recipes = (statusId != null)
//                    ? recipeDao.findByStatus(statusId)
//                    : recipeDao.findAll();
//
//            List<RecipeSummaryDto> recipeSummaryDtoList = RecipeMapper.toRecipeSummaryDtoList(recipes);
//
//            return Response.ok(recipeSummaryDtoList).build();
//        } catch (Exception e) {
//            System.err.println("RecipeResource.getRecipes - Error : " + e.getMessage());
//            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
//                    .entity(Map.of("error", "Unexpected error while retrieving recipes"))
//                    .build();
//        }
//    }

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

//    @GET
//    @Path("/published")
//    @Produces(MediaType.APPLICATION_JSON)
//    public Response getPublishedRecipes(@QueryParam("page") @DefaultValue("1") int page,
//                                        @QueryParam("size") @DefaultValue("12") int size) {
//        try {
//            RecipePage recipePage = new RecipePage(size, page);
//
//            RecipePageDto dto = recipeDao.findPublished(recipePage.getCurrentPage(), recipePage.getSize());
//
//            if (dto != null) {
//                return Response.ok(dto).build();
//            }
//            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
//                    .entity(Map.of("error", "Unexpected error while fetching recipes"))
//                    .build();
//
//        } catch (IllegalArgumentException e) {
//            String message = e.getMessage() != null ? e.getMessage() : "Invalid page or size";
//            return Response.status(Response.Status.BAD_REQUEST)
//                    .entity(Map.of("error", message))
//                    .build();
//
//        }
//    }

    @GET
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
            // TODO: use the api key or the JWT to find the requester email when it will implemented

            // TODO: Remove the business test from the resource
            LocalDate parsedPublishedFrom = (publishedFrom != null && !publishedFrom.isBlank())
                    ? LocalDate.parse(publishedFrom.trim())
                    : null;

            RecipeSearchCriteria criteria = RecipeSearchCriteria.newBuilder()
                    .keyword(keyword)
                    .ingredients(ingredients)
                    .tagIds(tagIds)
                    .author(author)
                    .fullText(fullText)
                    .publishedFrom(parsedPublishedFrom)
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