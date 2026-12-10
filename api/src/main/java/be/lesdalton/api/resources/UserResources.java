package be.lesdalton.api.resources;

import be.lesdalton.api.dao.UserDao;
import be.lesdalton.dto.UserLoginDto;
import be.lesdalton.dto.UserResponseDto;
import be.lesdalton.exception.BackendException;
import be.lesdalton.exception.ErrorCode;
import be.lesdalton.models.User;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


@Path("/user")
public class UserResources {
    private static final Logger LOG = LoggerFactory.getLogger(UserResources.class);


    @Inject
    private UserDao userDao;

    @POST
    @Path("/login")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response login(UserLoginDto loginRequest) throws BackendException
    {
        if (loginRequest == null || loginRequest.getEmail() == null || loginRequest.getEmail().isBlank()
                || loginRequest.getPassword() == null || loginRequest.getPassword().isBlank()) {
            throw new BackendException(ErrorCode.INVALID_INPUT, "Email or password cannot be blank");
        }
        User user = userDao.authenticate(loginRequest)
                .orElseThrow(() -> {
                    LOG.warn("Connection failed for {}", loginRequest.getEmail());
                    return new BackendException(ErrorCode.INVALID_CREDENTIAL,
                            "Incorrect email address or password");
                });

        LOG.info("Connexion succes for {}", user.getEmail());

        return Response.ok(new UserResponseDto(user.getEmail(), user.getFirstname(), user.getLastname())).build();
    }

}
