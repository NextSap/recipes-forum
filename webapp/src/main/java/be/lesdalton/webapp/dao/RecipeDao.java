package be.lesdalton.webapp.dao;

import be.lesdalton.dto.RecipeCreateRequestDto;
import be.lesdalton.dto.RecipePageDto;
import be.lesdalton.dto.RecipeSummaryDto;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import jakarta.enterprise.context.ApplicationScoped;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Arrays;
import java.util.List;

@ApplicationScoped
public class RecipeDao {

    private String endpoint;
    private HttpClient httpClient;
    private ObjectMapper objectMapper;

    @PostConstruct
    public void init() {
        endpoint = System.getenv("API_BASE_URL") + "/recipe";
        httpClient = HttpClient.newHttpClient();
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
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

    public RecipePageDto findPublished(int page, int size) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(endpoint + "/published?page=" + page + "&size=" + size))
                .header("Accept", "application/json")
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200){
            throw new IOException("API a répondu " + response.statusCode());
        } else {
            return objectMapper.readValue(response.body(), RecipePageDto.class);
        }
    }

    @PreDestroy
    public void destroy() {
        if (httpClient != null) httpClient.close();
    }
}