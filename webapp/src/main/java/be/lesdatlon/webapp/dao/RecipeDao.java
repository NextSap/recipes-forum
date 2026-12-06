package be.lesdatlon.webapp.dao;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.json.bind.Jsonb;
import be.lesdalton.models.Recipe;
import jakarta.json.bind.JsonbBuilder;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Optional;

@ApplicationScoped
public class RecipeDao implements Dao<Integer, Recipe> {

    private static final String ENDPOINT = "/recipe"; // TODO: get base url api from env
    private HttpClient httpClient;
    private Jsonb jsonb;

    @PostConstruct
    public void init() {
        httpClient = HttpClient.newHttpClient();
        jsonb = JsonbBuilder.create();
    }

    @Override
    public Optional<Recipe> findById(Integer id) {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(ENDPOINT + "/" + id))
                .GET()
                .build();

        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            return Optional.ofNullable(jsonb.fromJson(response.body(), Recipe.class));
        } catch (Exception exception) {
            // TODO handle exception
        }
        return Optional.empty();
    }

    @PreDestroy
    public void destroy() throws Exception {
        httpClient.close();
        jsonb.close();
    }
}
