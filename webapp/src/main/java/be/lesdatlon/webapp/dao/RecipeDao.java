package be.lesdatlon.webapp.dao;

import be.lesdalton.dto.requests.RecipeCreateRequestDto;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PreDestroy;
import be.lesdalton.models.Recipe;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Optional;

public class RecipeDao {

    private static final String ENDPOINT = "http://localhost:8080/api/recipe"; // TODO: get base url api from env
    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public Optional<Recipe> findById(Integer id) {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(ENDPOINT + "/" + id))
                .GET()
                .build();

        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            return Optional.ofNullable(objectMapper.readValue(response.body(), Recipe.class));
        } catch (Exception exception) {
            // TODO handle exception
        }
        return Optional.empty();
    }

    public boolean save(RecipeCreateRequestDto recipeCreateRequestDto) {
        try {
            String jsonPayload = objectMapper.writeValueAsString(recipeCreateRequestDto);

            HttpRequest apiRequest = HttpRequest.newBuilder()
                    .uri(URI.create(ENDPOINT))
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

    @PreDestroy
    public void destroy() {
        httpClient.close();
    }
}
