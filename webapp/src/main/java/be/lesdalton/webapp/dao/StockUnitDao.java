package be.lesdalton.webapp.dao;

import be.lesdalton.dao.Dao;
import be.lesdalton.exception.BackendException;
import be.lesdalton.exception.ErrorCode;
import be.lesdalton.models.StockUnit;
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
import java.util.Arrays;
import java.util.List;

@ApplicationScoped
public class StockUnitDao implements Dao<Integer, StockUnit> {

    private static final String DEFAULT_API_BASE_URL = "http://localhost:8080/api";
    private String endpoint;
    private HttpClient httpClient;
    private ObjectMapper objectMapper;

    @PostConstruct
    public void init() {
        String baseUrl = System.getenv("API_BASE_URL");
        if (baseUrl == null || baseUrl.isBlank()) {
            baseUrl = System.getProperty("api.base.url", DEFAULT_API_BASE_URL);
        }
        this.endpoint = baseUrl.replaceAll("/+$", "") + "/unit";
        this.httpClient = HttpClient.newHttpClient();
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public List<StockUnit> findAll() throws BackendException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(endpoint))
                .timeout(Duration.ofSeconds(10))
                .header("Accept", "application/json")
                .GET()
                .build();

        try {
            HttpResponse<String> response = httpClient.send(
                    request,
                    HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8)
            );

            if (response.statusCode() != 200) {
                throw new BackendException(
                        ErrorCode.TECHNICAL_ERROR,
                        "Erreur lors de la récupération des unités de mesure (HTTP " + response.statusCode() + ")."
                );
            }

            StockUnit[] array = objectMapper.readValue(response.body(), StockUnit[].class);
            return array != null ? Arrays.asList(array) : List.of();
        } catch (BackendException e) {
            throw e;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new BackendException(ErrorCode.TECHNICAL_ERROR, "Requête interrompue.", e);
        } catch (IOException e) {
            throw new BackendException(ErrorCode.TECHNICAL_ERROR, "API injoignable.", e);
        }
    }

    @PreDestroy
    public void destroy() {
        if (httpClient != null) {
            httpClient.close();
        }
    }
}
