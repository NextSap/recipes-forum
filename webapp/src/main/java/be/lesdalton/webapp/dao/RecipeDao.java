package be.lesdalton.webapp.dao;

import be.lesdalton.dao.IRecipeDao;
import be.lesdalton.dto.RecipeCreateRequestDto;
import be.lesdalton.dto.RecipePageDto;
import be.lesdalton.dto.RecipeSummaryDto;
import be.lesdalton.enums.ScopeEnum;
import be.lesdalton.exception.BackendException;
import be.lesdalton.exception.ErrorCode;
import be.lesdalton.models.ModerationSelection;
import be.lesdalton.models.Recipe;
import be.lesdalton.models.RecipePage;
import be.lesdalton.models.RecipeSearchCriteria;
import be.lesdalton.models.User;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import jakarta.enterprise.context.ApplicationScoped;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;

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

    public boolean delete(Recipe recipe, User auth_user) {
        try {
            String authToken = auth_user.getAuthToken() == null ? "" : auth_user.getAuthToken();

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(endpoint + "/" + recipe.getId()))
                    .header("X-Auth-Token", authToken)
                    .DELETE()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200)
                return true;

            System.err.println("Erreur API lors de delete(" + recipe.getId() + ") - Code "
                    + response.statusCode() + " : " + response.body());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public Optional<Recipe> findById(Integer recipeId) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(endpoint + "/" + recipeId))
                    .header("Accept", "application/json")
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                Recipe recipe = objectMapper.readValue(response.body(), Recipe.class);
                return Optional.of(recipe);
            }

            if (response.statusCode() == 404) {
                return Optional.empty();
            }

            System.err.println("Erreur API lors de findById(" + recipeId + ") - Code "
                    + response.statusCode() + " : " + response.body());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return Optional.empty();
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

    public List<RecipeSummaryDto> findByStatus(int statusId, User auth_user) {
        try {
            String authToken = auth_user.getAuthToken() == null ? "" : auth_user.getAuthToken();

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(endpoint + "?status=" + statusId))
                    .header("Accept", "application/json")
                    .header("X-Auth-Token", authToken)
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

    @Override
    public Optional<Integer> incrementViews(int recipeId) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(endpoint + "/" + recipeId + "/views"))
                    .header("Accept", "application/json")
                    .POST(HttpRequest.BodyPublishers.noBody())
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                return Optional.of(objectMapper.readTree(response.body()).get("views").asInt());
            }

            System.err.println("Erreur API (" + recipeId + ") - Code "
                    + response.statusCode() + " : " + response.body());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

    public boolean save(RecipeCreateRequestDto recipeCreateRequestDto, User authUser) {
        try {
            String jsonPayload = objectMapper.writeValueAsString(recipeCreateRequestDto);
            String authToken = authUser.getAuthToken() == null ? "" : authUser.getAuthToken();

            HttpRequest apiRequest = HttpRequest.newBuilder()
                    .uri(URI.create(endpoint))
                    .header("Content-Type", "application/json")
                    .header("X-Auth-Token", authToken)
                    .POST(HttpRequest.BodyPublishers.ofString(jsonPayload))
                    .build();

            HttpResponse<String> apiResponse = httpClient.send(apiRequest, HttpResponse.BodyHandlers.ofString());

            return apiResponse.statusCode() == 201;
        } catch (Exception exception) {
            exception.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean update(Recipe recipe, User authUser) {
        try {
            String jsonBody = objectMapper.writeValueAsString(recipe);
            String authToken = authUser.getAuthToken() == null ? "" : authUser.getAuthToken();

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(endpoint + "/" + recipe.getId()))
                    .header("Content-Type", "application/json")
                    .header("X-Auth-Token", authToken)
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

    public boolean updateStatus(List<Integer> recipeIdList, int statusId, User auth_user) {
        try {
            String jsonPayload = objectMapper.writeValueAsString(Map.of("recipeIdList", recipeIdList, "statusId", statusId));
            String authToken = auth_user.getAuthToken() == null ? "" : auth_user.getAuthToken();

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(endpoint + "/updateStatus"))
                    .header("Content-Type", "application/json")
                    .header("X-Auth-Token", authToken)
                    .method("PUT", HttpRequest.BodyPublishers.ofString(jsonPayload))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) return true;
        } catch (Exception exception) {
            exception.printStackTrace();
        }
        return false;
    }

    public boolean rejectPartialRecipes(Map<Integer, ModerationSelection> selectionMap, User authUser) {
        try {
            String jsonPayload = objectMapper.writeValueAsString(selectionMap);
            String authToken = (authUser != null && authUser.getAuthToken() != null)
                    ? authUser.getAuthToken()
                    : "";

            HttpRequest.Builder builder = HttpRequest.newBuilder()
                    .uri(URI.create(endpoint + "/rejectPartial"))
                    .header("Content-Type", "application/json")
                    .method("PUT", HttpRequest.BodyPublishers.ofString(jsonPayload));

            if (!authToken.isBlank()) {
                builder.header("X-Auth-Token", authToken.trim());
            }

            HttpRequest request = builder.build();
            LOG.info(jsonPayload);
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) return true;
            LOG.warn("Échec rejet partiel API - HTTP {} : {}", response.statusCode(), response.body());
        } catch (Exception exception) {
            LOG.error("echec de rejet API", exception);
            exception.printStackTrace();
        }
        return false;
    }

    @Override
    public RecipePage findRecipes(RecipeSearchCriteria criteria, ScopeEnum scope, String apiKey) throws BackendException {
        try {
            URI uri = buildSearchUri(endpoint, criteria, scope);
            HttpRequest.Builder requestBuilder = HttpRequest.newBuilder()
                    .uri(uri)
                    .timeout(Duration.ofSeconds(10))
                    .header("Accept", "application/json")
                    .GET();

            if (apiKey != null && !apiKey.isBlank()) {
                requestBuilder.header("api-key", apiKey.trim());
            }

            HttpResponse<String> response = httpClient.send(
                    requestBuilder.build(),
                    HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8)
            );

            // TODO: Be more accurate for the return of error messages
            switch (response.statusCode()) {
                case 200 -> { }
                case 400 -> throw new BackendException(ErrorCode.INVALID_INPUT, extractError(response.body(), "Critères de recherche invalides."));
                case 401, 403 -> throw new BackendException(ErrorCode.FORBIDDEN_OPERATION, extractError(response.body(), "Accès refusé."));
                default -> throw new BackendException(ErrorCode.TECHNICAL_ERROR, "Erreur lors de la récupération des recettes (HTTP " + response.statusCode() + ").");
            }

            return objectMapper.readValue(response.body(), RecipePage.class);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new BackendException(ErrorCode.TECHNICAL_ERROR, "La requête vers l'API a été interrompue.", e);
        } catch (IOException e) {
            e.printStackTrace();
            throw new BackendException(
                    ErrorCode.TECHNICAL_ERROR, "Impossible de contacter l'API de recettes"
            );
        }
    }

    private URI buildSearchUri(String targetUrl, RecipeSearchCriteria criteria, ScopeEnum scope) {
        List<String> params = new ArrayList<>();
        addParam(params, "scope", scope.name());
        addParam(params, "page", String.valueOf(criteria.getPage()));
        addParam(params, "keyword", criteria.getKeyword());
        addParam(params, "fullText", criteria.getFullText());
        addParam(params, "author", criteria.getAuthor());
        addParam(params, "status", criteria.getStatus());

        if (criteria.getSortBy() != null) {
            addParam(params, "sortBy", criteria.getSortBy().name());
        }

        if (criteria.getSortDir() != null) {
            addParam(params, "sortDir", criteria.getSortDir().name());
        }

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

        return URI.create(targetUrl + "/explore" + "?" + String.join("&", params));
    }

    private void addParam(List<String> params, String key, String value) {
        if (value != null && !value.isBlank()) {
            params.add(encode(key) + "=" + encode(value.trim()));
        }
    }

    private String extractError(String body, String fallback) {
        try {
            var node = objectMapper.readTree(body).get("error");
            return node != null ? node.asText() : fallback;
        } catch (Exception e) {
            return fallback;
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