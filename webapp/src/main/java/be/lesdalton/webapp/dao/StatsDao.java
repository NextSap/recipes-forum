package be.lesdalton.webapp.dao;

import be.lesdalton.dto.StatsDto;
import be.lesdalton.exception.BackendException;
import be.lesdalton.exception.ErrorCode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import jakarta.enterprise.context.ApplicationScoped;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

@ApplicationScoped
public class StatsDao {

    private String endpoint;
    private HttpClient httpClient;
    private ObjectMapper objectMapper;

    @PostConstruct
    public void init() {
        endpoint = System.getenv("API_BASE_URL") + "/stats";
        httpClient = HttpClient.newHttpClient();
        objectMapper = new ObjectMapper();
    }

    public StatsDto getStats(String authToken) throws BackendException {
        return send(HttpRequest.newBuilder().uri(URI.create(endpoint)).GET(), authToken, 200);
    }

    public StatsDto recompute(String authToken) throws BackendException {
        return send(HttpRequest.newBuilder().uri(URI.create(endpoint)).POST(HttpRequest.BodyPublishers.noBody()), authToken, 201);
    }

    private StatsDto send(HttpRequest.Builder builder, String authToken, int expectedStatus) throws BackendException {
        if (authToken == null || authToken.isBlank()) {
            throw new BackendException(ErrorCode.FORBIDDEN_OPERATION, "Authentification requise.");
        }
        try {
            HttpRequest request = builder
                    .timeout(Duration.ofSeconds(10))
                    .header("Accept", "application/json")
                    .header("X-Auth-Token", authToken.trim())
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));

            int status = response.statusCode();
            if (status == expectedStatus) {
                return objectMapper.readValue(response.body(), StatsDto.class);
            }
            if (status == 401 || status == 403) {
                throw new BackendException(ErrorCode.FORBIDDEN_OPERATION, "Accès réservé aux modérateurs et administrateurs.");
            }
            throw new BackendException(ErrorCode.TECHNICAL_ERROR, "Erreur de l'API (HTTP " + status + ").");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new BackendException(ErrorCode.TECHNICAL_ERROR, "La requête vers l'API a été interrompue.", e);
        } catch (IOException e) {
            throw new BackendException(ErrorCode.TECHNICAL_ERROR, "Impossible de contacter l'API.", e);
        }
    }

    @PreDestroy
    public void destroy() {
        if (httpClient != null) httpClient.close();
    }
}
