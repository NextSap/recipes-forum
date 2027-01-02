package be.lesdalton.api.resources;

import be.lesdalton.api.dao.StatsDao;
import be.lesdalton.dto.StatsDto;
import be.lesdalton.exception.BackendException;
import filter.AuthContextResolver;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import static be.lesdalton.api.utils.ResourceUtils.error;

@Path("/stats")
public class StatsResource {

    private static final String TOKEN = "X-Auth-Token";

    @Inject
    private StatsDao statsDao;
    @Inject
    private AuthContextResolver verifyToken;

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getStats(@HeaderParam(TOKEN) String headers) throws BackendException {
        try {
            String email = verifyToken.resolveRequesterEmail(headers);
            if (email == null) {
                return error(Response.Status.UNAUTHORIZED, "Token d'authentification absent ou invalide.");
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
    public Response recompute(@HeaderParam(TOKEN) String headers) throws BackendException {
        try {
            String email = verifyToken.resolveRequesterEmail(headers);
            if (email == null) {
                return error(Response.Status.UNAUTHORIZED, "Token d'authentification absent ou invalide.");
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
