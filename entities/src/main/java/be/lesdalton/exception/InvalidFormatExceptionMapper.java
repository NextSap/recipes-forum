package be.lesdalton.exception;

import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

@Provider
public class InvalidFormatExceptionMapper implements ExceptionMapper<InvalidFormatException> {

    private static final Logger LOG = LoggerFactory.getLogger(InvalidFormatExceptionMapper.class);

    @Override
    public Response toResponse(InvalidFormatException ex) {
        LOG.warn("Format invalide (type attendu : {}) : {}",
                ex.getTargetType() != null ? ex.getTargetType().getSimpleName() : "inconnu",
                ex.getOriginalMessage());

        Response.Status status = Response.Status.BAD_REQUEST;

        return Response.status(status)
                .type(MediaType.APPLICATION_JSON)
                .entity(Map.of(
                        "status", status.getStatusCode(),
                        "error", status.getReasonPhrase(),
                        "message", "Une valeur de la requête n'a pas le format attendu"
                ))
                .build();
    }
}