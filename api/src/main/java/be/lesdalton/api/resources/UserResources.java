package be.lesdalton.api.resources;

import be.lesdalton.api.dao.UserDao;
import be.lesdalton.dto.UserLoginDto;
import be.lesdalton.dto.UserResponseDto;
import be.lesdalton.exception.BackendException;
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

        User user = new User();
        user.setEmail(loginRequest.getEmail());
        user.auth(userDao, loginRequest.getPassword());

        LOG.info("Connexion succes for {}", user.getEmail());

        return Response.ok(new UserResponseDto(user.getEmail(), user.getFirstname(), user.getLastname())).build();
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
            return Response.status(Response.Status.CREATED).entity(user).build();
        }
        return Response.status(Response.Status.CONFLICT).build();
    }

}
