package dao;

import dto.UserLoginDto;
import entity.User;
import exception.BackendException;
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

    // idempotence
    private boolean initialized = false;

    // ctor
    public UserDao() {
        init();
    }
    // init
    @PostConstruct
    public void init() {
        if (initialized) {
            return;
        }
        String configuredUrl = System.getenv("API_BASE_URL");
        if (configuredUrl == null || configuredUrl.isBlank()) {
            configuredUrl = System.getProperty("api.base.url", DEFAULT_API_BASE_URL);
        }
        this.baseUrl = configuredUrl.replaceAll("/+$", "");

        this.httpClient = HttpClient.newHttpClient();
        this.jsonb = JsonbBuilder.create();
        this.initialized = true;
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

            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                if (response.body() == null || response.body().isBlank()) {
                    return Optional.empty();
                }
                return Optional.ofNullable(jsonb.fromJson(response.body(), User.class));
            }
            if (response.statusCode() != 404) {
                System.err.println("UserDao.findById - HTTP " + response.statusCode() + " pour URI " + uri);
            }
            return Optional.empty();

        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            return Optional.empty();
        } catch (Exception exception) {
            return Optional.empty();
        }
    }

    public Optional<User> authenticate(UserLoginDto requestDto) throws BackendException
    {
        if (requestDto == null) {
            return Optional.empty();
        }

        URI uri = URI.create(baseUrl + USER_PATH + "/login");
        String jsonBody = jsonb.toJson(requestDto);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(uri)
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        try {
            HttpResponse<String> response =
                    httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 401 || response.statusCode() == 404) {
                return Optional.empty();
            }
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                System.err.println("UserDao.authenticate - HTTP " + response.statusCode() + " pour URI " + uri);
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
            System.err.println("UserDao.authenticate - Erreur : " + exception.getMessage());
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
