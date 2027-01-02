package be.lesdalton.api.resources;

import be.lesdalton.api.dao.UserDao;
import be.lesdalton.dto.UserLoginDto;
import be.lesdalton.dto.UserResponseDto;
import be.lesdalton.exception.BackendException;
import be.lesdalton.models.User;
import filter.AuthContextResolver;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;


@Path("/user")
public class UserResources {
    private static final Logger LOG = LoggerFactory.getLogger(UserResources.class);
    private static final String TOKEN = "X-Auth-Token";


    @Inject
    private UserDao userDao;
    @Inject
    private AuthContextResolver verifyToken;

    @POST
    @Path("/login")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response login(UserLoginDto loginRequest) throws BackendException
    {
        User user = new User();
        user.setEmail(loginRequest.getEmail());
        User authenticated = user.auth(userDao, loginRequest.getPassword());

        LOG.info("Connexion succes for {}", user.getEmail());

        return Response.ok(authenticated).build();
    }

    @POST
    @Path("/sign-in")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response signIn(User user) throws BackendException {
        if (user == null) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }

        boolean isCreated = user.createAccount(userDao);
        if (isCreated) {
            user.deletePassword();
            LOG.info("auth_token{}", user.getAuthToken() );
            return Response.status(Response.Status.CREATED).entity(user).build();
        }
        return Response.status(Response.Status.CONFLICT).build();
    }

    @POST
    @Path("/logout")
    @Produces(MediaType.APPLICATION_JSON)
    public Response logout(@HeaderParam(TOKEN) String headers) throws BackendException {
        String token = verifyToken.extractToken(headers);

        if (token != null) {
            userDao.revokeAuthToken(token);
        }

        return Response.noContent().build(); // 204
    }

}
