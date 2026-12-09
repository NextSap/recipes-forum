package be.lesdalton.webapp.dao;

import be.lesdalton.dto.RecipeCreateRequestDto;
import be.lesdalton.dto.RecipeSummaryDto;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Arrays;
import java.util.List;

public class RecipeDao {

    private final String endpoint;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public RecipeDao() {
        endpoint = System.getenv("API_BASE_URL") + "/recipe";
        httpClient = HttpClient.newHttpClient();
        objectMapper = new ObjectMapper();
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
}
