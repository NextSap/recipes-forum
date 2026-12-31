package be.lesdalton.webapp.dao;

import be.lesdalton.dao.IRecipeDao;
import be.lesdalton.dto.RecipeCreateRequestDto;
import be.lesdalton.dto.RecipePageDto;
import be.lesdalton.dto.RecipeSummaryDto;
import be.lesdalton.models.ModerationSelection;
import be.lesdalton.models.Recipe;
import be.lesdalton.webapp.servlets.ValidateStepServlet;
import com.fasterxml.jackson.databind.DeserializationFeature;
import be.lesdalton.exception.BackendException;
import be.lesdalton.models.RecipePage;
import be.lesdalton.models.RecipeSearchCriteria;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import jakarta.enterprise.context.ApplicationScoped;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

@ApplicationScoped
public class RecipeDao implements IRecipeDao {

    private String endpoint;
    private HttpClient httpClient;
    private ObjectMapper objectMapper;
    private static final Logger LOG = LoggerFactory.getLogger(RecipeDao.class);


    @PostConstruct
    public void init() {
        endpoint = System.getenv("API_BASE_URL") + "/recipe";
        httpClient = HttpClient.newHttpClient();
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    public Recipe findById(int recipeId) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(endpoint + "/" + recipeId))
                    .header("Accept", "application/json")
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                return objectMapper.readValue(response.body(), Recipe.class);
            }

            if (response.statusCode() == 404) {
                return null;
            }

            System.err.println("Erreur API lors de findById(" + recipeId + ") - Code "
                    + response.statusCode() + " : " + response.body());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<RecipeSummaryDto> findByStatus(int statusId) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(endpoint + "?status=" + statusId))
                    .header("Accept", "application/json")
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                RecipeSummaryDto[] recipeSummaryDtoArray = objectMapper.readValue(response.body(), RecipeSummaryDto[].class);
                return Arrays.asList(recipeSummaryDtoArray);
            } else {
                System.err.println("API Error (" + response.statusCode() + ") : " + response.body());
                return List.of();
            }
        } catch (Exception exception) {
            exception.printStackTrace();
            return List.of();
        }
    }

    public boolean save(RecipeCreateRequestDto recipeCreateRequestDto) {
        try {
            String jsonPayload = objectMapper.writeValueAsString(recipeCreateRequestDto);

            HttpRequest apiRequest = HttpRequest.newBuilder()
                    .uri(URI.create(endpoint))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonPayload))
                    .build();

            HttpResponse<String> apiResponse = httpClient.send(apiRequest, HttpResponse.BodyHandlers.ofString());

            return apiResponse.statusCode() == 201;
        } catch (Exception exception) {
            exception.printStackTrace();
        }
        return false;
    }

    public boolean update(Recipe recipe) {
        try {
            String jsonBody = objectMapper.writeValueAsString(recipe);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(endpoint + "/" + recipe.getId()))
                    .header("Content-Type", "application/json")
                    .PUT(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            return response.statusCode() == 200;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public RecipePageDto findPublished(int page, int size) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(endpoint + "/published?page=" + page + "&size=" + size))
                .header("Accept", "application/json")
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new IOException("API a répondu " + response.statusCode());
        } else {
            return objectMapper.readValue(response.body(), RecipePageDto.class);
        }
    }

    public boolean validateRecipes(List<Integer> recipeIdList) {
        try {
            String jsonPayload = objectMapper.writeValueAsString(recipeIdList);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(endpoint + "/validate"))
                    .header("Content-Type", "application/json")
                    .method("PUT", HttpRequest.BodyPublishers.ofString(jsonPayload))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) return true;
        } catch (Exception exception) {
            exception.printStackTrace();
        }
        return false;
    }

    public boolean rejectRecipes(List<Integer> recipeIdList){
        try {
            String jsonPayload = objectMapper.writeValueAsString(recipeIdList);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(endpoint + "/reject"))
                    .header("Content-Type", "application/json")
                    .method("PUT", HttpRequest.BodyPublishers.ofString(jsonPayload))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) return true;
        } catch (Exception exception) {
            LOG.error("echec de rejet API",exception);
            exception.printStackTrace();
        }
        return false;
    }

    public boolean rejectPartialRecipes(Map<Integer, ModerationSelection> selectionMap)
    {
        try {
            String jsonPayload = objectMapper.writeValueAsString(selectionMap); // regarder si le mapping est bon !

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(endpoint + "/rejectPartial"))
                    .header("Content-Type", "application/json")
                    .method("PUT", HttpRequest.BodyPublishers.ofString(jsonPayload))
                    .build();
            LOG.info(jsonPayload);
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) return true;
        } catch (Exception exception) {
            LOG.error("echec de rejet API",exception);
            exception.printStackTrace();
        }
        return false;
    }
  
    @Override
    public RecipePage findRecipes(RecipeSearchCriteria criteria, String apiKey) throws IOException, InterruptedException, BackendException {
        URI uri = buildSearchUri(criteria);

        HttpRequest.Builder requestBuilder = HttpRequest.newBuilder()
                .uri(uri)
                .header("Accept", "application/json")
                .GET();

        if (apiKey != null && !apiKey.isBlank()) {
            requestBuilder.header("api-key", apiKey.trim());
        }

        HttpResponse<String> response = httpClient.send(
                requestBuilder.build(),
                HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8)
        );

        if (response.statusCode() != 200) {
            throw new IllegalStateException("Erreur lors de la récupération des recettes (HTTP " + response.statusCode() + ").");
        }

        return objectMapper.readValue(response.body(), RecipePage.class);
    }

    private URI buildSearchUri(RecipeSearchCriteria criteria) {
        if (criteria == null) {
            return URI.create(endpoint);
        }

        List<String> params = new ArrayList<>();
        addParam(params, "page", String.valueOf(criteria.getPage()));
        addParam(params, "keyword", criteria.getKeyword());
        addParam(params, "author", criteria.getAuthor());
        addParam(params, "fullText", criteria.getFullText());
        addParam(params, "status", criteria.getStatus());
        addParam(params, "sortBy", criteria.getSortBy().name());
        addParam(params, "sortDir", criteria.getSortDir().name());

        if (criteria.getPublishedFrom() != null) {
            addParam(params, "publishedFrom", criteria.getPublishedFrom().toString());
        }

        if (criteria.getIngredients() != null) {
            for (String ingredient : criteria.getIngredients()) {
                addParam(params, "ingredient", ingredient);
            }
        }

        if (criteria.getTagIds() != null) {
            for (Integer tagId : criteria.getTagIds()) {
                if (tagId != null) {
                    addParam(params, "tagId", String.valueOf(tagId));
                }
            }
        }

        return URI.create(endpoint + "/find" + "?" + String.join("&", params));
    }

    private void addParam(List<String> params, String key, String value) {
        if (value != null && !value.isBlank()) {
            params.add(encode(key) + "=" + encode(value.trim()));
        }
    }

    private String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    @PreDestroy
    public void destroy() {
        if (httpClient != null) httpClient.close();
    }
}