package dao;

import be.lesdalton.User;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Optional;

@ApplicationScoped
public class UserDao implements Dao<String, User> {

    private static final String DEFAULT_API_BASE_URL = "http://localhost:8080/api"; // security if variable not in env
    private static final String USER_PATH = "/user";

    private String baseUrl;
    private HttpClient httpClient;
    private Jsonb jsonb;

    // init
    @PostConstruct
    public void init() {
        String configuredUrl = System.getenv("API_BASE_URL");
        if (configuredUrl == null || configuredUrl.isBlank()) {
            configuredUrl = System.getProperty("api.base.url", DEFAULT_API_BASE_URL);
        }
        this.baseUrl = configuredUrl.replaceAll("/+$", "");

        this.httpClient = HttpClient.newHttpClient();
        this.jsonb = JsonbBuilder.create();
    }
    // dao implementation
    @Override
    public Optional<User> findById(String id) {
        String cleanId = id == null ? "" : id.replaceAll("^/+", "");
        URI uri = URI.create(baseUrl + USER_PATH + "/" + cleanId);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(uri)
                .GET()
                .build();

        try {
            HttpResponse<String> response =
                    httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 404) {
                return Optional.empty();
            }
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                return Optional.empty();
            }
            if (response.body() == null || response.body().isBlank()) {
                return Optional.empty();
            }

            return Optional.ofNullable(jsonb.fromJson(response.body(), User.class));
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            return Optional.empty();
        } catch (Exception exception) {
            return Optional.empty();
        }
    }
    // closure
    @PreDestroy
    public void destroy() throws Exception {
        if (httpClient != null) {
            httpClient.close();
        }
        if (jsonb != null) {
            jsonb.close();
        }
    }
}
