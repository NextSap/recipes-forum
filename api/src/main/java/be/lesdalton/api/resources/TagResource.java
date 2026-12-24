package be.lesdalton.api.resources;

import be.lesdalton.api.dao.TagDao;
import be.lesdalton.exception.BackendException;
import be.lesdalton.models.Tag;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

@Path("/tag")
@Produces(MediaType.APPLICATION_JSON)
public class TagResource {

    @Inject
    private TagDao tagDao;

    @GET
    public Response getAllTags() throws BackendException {
        List<Tag> tags = Tag.findAll(tagDao);
        return Response.ok(tags).build();
    }
}
