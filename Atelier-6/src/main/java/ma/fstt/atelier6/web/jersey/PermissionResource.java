package ma.fstt.atelier6.web.jersey;

import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import ma.fstt.atelier6.dto.PermissionDTO;
import ma.fstt.atelier6.service.PermissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Path("/permissions")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class PermissionResource {

    @Autowired
    private PermissionService permissionService;

    @GET
    @PreAuthorize("hasAnyRole('ADMIN', 'USER') or hasAuthority('PROFILE_READ')")
    public List<PermissionDTO> getAllPermissions() {
        return permissionService.getAllPermissions();
    }

    @GET
    @Path("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER') or hasAuthority('PROFILE_READ')")
    public Response getPermissionById(@PathParam("id") Long id) {
        return Response.ok(permissionService.getPermissionById(id)).build();
    }

    @POST
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('PROFILE_WRITE')")
    public Response createPermission(@Valid PermissionDTO dto) {
        PermissionDTO created = permissionService.createPermission(dto);
        return Response.status(Response.Status.CREATED).entity(created).build();
    }

    @PUT
    @Path("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('PROFILE_WRITE')")
    public Response updatePermission(@PathParam("id") Long id, PermissionDTO dto) {
        return Response.ok(permissionService.updatePermission(id, dto)).build();
    }

    @DELETE
    @Path("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('PROFILE_WRITE')")
    public Response deletePermission(@PathParam("id") Long id) {
        permissionService.deletePermission(id);
        return Response.noContent().build();
    }
}
