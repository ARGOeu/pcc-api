package gr.grnet.pccapi.client.pisi;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface PisiClient {


    @GET
    @Path("/api/prefixes/{prefix}")
    PisiClientPrefixSummary get(
            @PathParam("prefix") String prefix);

}
