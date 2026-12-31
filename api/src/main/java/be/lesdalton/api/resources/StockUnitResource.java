package be.lesdalton.api.resources;

import be.lesdalton.api.dao.StockUnitDao;
import be.lesdalton.exception.BackendException;
import be.lesdalton.models.Product;
import be.lesdalton.models.StockUnit;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.awt.*;
import java.util.List;

@Path("/unit")
@Produces(MediaType.APPLICATION_JSON)
public class StockUnitResource {

    @Inject
    private StockUnitDao stockUnitDao;

    @GET
    public Response getAllUnits() throws BackendException {
        List<StockUnit> stockUnits = StockUnit.findAll(stockUnitDao);
        return Response.ok(stockUnits).build();
    }
}
