package be.lesdalton.api.utils;

import jakarta.ws.rs.core.Response;

import java.util.Map;

public class ResourceUtils {
    public static Response error(Response.Status status, String message) {
        return Response.status(status).entity(Map.of("error", message)).build();
    }
}
