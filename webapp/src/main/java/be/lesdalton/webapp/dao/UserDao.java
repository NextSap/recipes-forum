package be.lesdalton.webapp.dao;

import be.lesdalton.dao.Dao;
import be.lesdalton.models.User;
import be.lesdalton.webapp.servlets.LoginServlet;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import jakarta.enterprise.context.ApplicationScoped;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Map;
import java.util.Optional;

@ApplicationScoped
public class UserDao implements Dao<String, User> {
    private static final Logger LOG = LoggerFactory.getLogger(UserDao.class);

    private static final String DEFAULT_API_BASE_URL = "http://localhost:8080/api"; // security if variable not in env
    private static final String USER_PATH = "/user";

    private String baseUrl;
    private HttpClient httpClient;
    private ObjectMapper objectMapper;


    // init
    @PostConstruct
    public void init() {
        String configuredUrl = System.getenv("API_BASE_URL");
        if (configuredUrl == null || configuredUrl.isBlank()) {
            configuredUrl = System.getProperty("api.base.url", DEFAULT_API_BASE_URL);
        }
        this.baseUrl = configuredUrl.replaceAll("/+$", "");
        this.httpClient = HttpClient.newHttpClient();
        this.objectMapper = new ObjectMapper();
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

            if (response.statusCode() == 200 && response.body() != null && !response.body().isBlank()) {
                return Optional.ofNullable(objectMapper.readValue(response.body(), User.class));
            } else {
                System.err.println("UserDao.findById - HTTP " + response.statusCode() + " pour URI " + uri);
            }
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
        } catch (Exception exception) {
            System.err.println("UserDao.findById - Erreur : " + exception.getMessage());
        }
        return Optional.empty();
    }

    public Optional<User> authenticate(User user)
    {
        if (user == null) {
            return Optional.empty();
        }

        URI uri = URI.create(baseUrl + USER_PATH + "/login");

        try {
            Map<String, String> payload = Map.of(
                    "email", user.getEmail(),
                    "password", user.getPassword()
            );
            String jsonBody = objectMapper.writeValueAsString(payload);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(uri)
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .build();

            HttpResponse<String> response =
                    httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200 && response.body() != null && !response.body().isBlank()) {
                return Optional.ofNullable(objectMapper.readValue(response.body(), User.class));
            } else {
                System.err.println("UserDao.authenticate - HTTP " + response.statusCode() + " pour URI " + uri);
            }
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
        } catch (Exception exception) {
            System.err.println("UserDao.authenticate - Erreur : " + exception.getMessage());
        }
        return Optional.empty();
    }

    public Optional<User> createAccount(User user){
        if(user == null)
        {
            return Optional.empty();
        }
        URI uri = URI.create(baseUrl + USER_PATH + "/sign-in");

        try{
            Map<String, String> payload = Map.of(
                    "email", user.getEmail(),
                    "firstname", user.getFirstname(),
                    "lastname", user.getLastname(),
                    "password", user.getPassword()
            );
            String jsonBody = objectMapper.writeValueAsString(payload);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(uri)
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .build();

            HttpResponse<String> response =
                    httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 201) {
                if (response.body() != null && !response.body().isBlank()) {
                    return Optional.ofNullable(objectMapper.readValue(response.body(), User.class));
                }
                return Optional.of(user);
            }
            System.err.println("UserDao.createAccount - HTTP " + response.statusCode()
                    + " pour URI " + uri + " | body: " + response.body());
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
        } catch (Exception exception) {
            System.err.println("UserDao.createAccount - Erreur : " + exception.getMessage());
        }
        return Optional.empty();
    }

    public void revokeAuthToken(User authUser) {
        if (authUser == null) {
            return;
        }

        URI uri = URI.create(baseUrl + USER_PATH + "/logout");
        String authToken = authUser.getAuthToken();

        HttpRequest.Builder builder = HttpRequest.newBuilder().uri(uri);
        if (authToken != null && !authToken.isBlank()) {
            builder.header("X-Auth-Token", authToken.trim());
        }

        HttpRequest request = builder
                .POST(HttpRequest.BodyPublishers.noBody())
                .build();

        try {
            HttpResponse<String> response =
                    httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200 && response.statusCode() != 204) {
                System.err.println("UserDao.clearAuthToken - HTTP " + response.statusCode() + " pour URI " + uri);
            }
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
        } catch (Exception exception) {
            System.err.println("UserDao.clearAuthToken - Erreur : " + exception.getMessage());
        }
    }

    // closure
    @PreDestroy
    public void destroy() throws Exception {
        if (httpClient != null) {
            httpClient.close();
        }
    }
}