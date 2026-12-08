package be.lesdatlon.webapp.dao;

import be.lesdalton.dto.requests.RecipeCreateRequestDto;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class RecipeDao {

    private final String endpoint;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public RecipeDao() {
        endpoint = System.getenv("API_BASE_URL") + "/recipe";
        httpClient = HttpClient.newHttpClient();
        objectMapper = new ObjectMapper();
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
}
