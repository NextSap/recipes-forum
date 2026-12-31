package be.lesdalton.api.resources;

import be.lesdalton.api.dao.StatsDao;
import be.lesdalton.dto.StatsDto;
import be.lesdalton.exception.BackendException;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import static be.lesdalton.api.utils.ResourceUtils.error;

@Path("/stats")
public class StatsResource {

    @Inject
    private StatsDao statsDao;

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getStats(@HeaderParam("api-key") String apiKey) throws BackendException {
        try {
            // String email = statsDao.findEmailByApiKey(apiKey); TODO: When the api key will be there
            String email = "jean@admin.be";
            if (email == null) {
                return error(Response.Status.UNAUTHORIZED, "Clé d'API absente ou invalide.");
            }
            StatsDto stats = statsDao.getStats(email);
            return Response.ok(stats).build();
        } catch (Exception e) {
            System.err.println("StatsResource.getStats - " + e.getMessage());
            return error(Response.Status.INTERNAL_SERVER_ERROR, "Erreur interne.");
        }
    }

    @POST
    @Produces(MediaType.APPLICATION_JSON)
    public Response recompute(@HeaderParam("api-key") String apiKey) throws BackendException {
        try {
            // String email = statsDao.findEmailByApiKey(apiKey);
            String email = "jean@admin.be";
            if (email == null) {
                return error(Response.Status.UNAUTHORIZED, "Clé d'API absente ou invalide.");
            }
            statsDao.recompute(email);
            return Response.status(Response.Status.CREATED)
                    .header("Location", "/stats")
                    .entity(statsDao.getStats(email))
                    .build();
        } catch (Exception e) {
            System.err.println("StatsResource.recompute - " + e.getMessage());
            return error(Response.Status.INTERNAL_SERVER_ERROR, "Erreur interne.");
        }
    }
}
