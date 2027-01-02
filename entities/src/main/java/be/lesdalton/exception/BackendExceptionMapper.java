package be.lesdalton.exception;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

@Provider
public class BackendExceptionMapper implements ExceptionMapper<BackendException> {

    private static final Logger LOG = LoggerFactory.getLogger(BackendExceptionMapper.class);

    @Override
    public Response toResponse(BackendException ex) {
        Response.Status status = toHttpStatus(ex.getErrorCode());
        String message = ex.getMessage();

        if (status.getFamily() == Response.Status.Family.SERVER_ERROR) {
            LOG.error("Erreur serveur [{}] : {}", ex.getErrorCode(), message, ex);
            message = "Une erreur interne est survenue";
        } else {
            LOG.warn("Erreur client [{}] : {}", ex.getErrorCode(), message);
        }

        return Response.status(status)
                .type(MediaType.APPLICATION_JSON)
                .entity(Map.of(
                        "status", status.getStatusCode(),
                        "error", status.getReasonPhrase(),
                        "message", message != null ? message : ""
                ))
                .build();
    }


    private Response.Status toHttpStatus(ErrorCode code) {
        return switch (code) {
            case USER_NOT_FOUND, RECIPE_NOT_FOUND      -> Response.Status.NOT_FOUND;
            case USER_ALREADY_EXISTS, OLD_RECIPE_VERSION -> Response.Status.CONFLICT;
            case INVALID_INPUT       -> Response.Status.BAD_REQUEST;
            case FORBIDDEN_OPERATION -> Response.Status.FORBIDDEN;
            case TECHNICAL_ERROR     -> Response.Status.INTERNAL_SERVER_ERROR;
            case INVALID_CREDENTIAL  -> Response.Status.UNAUTHORIZED;
        };
    }
}