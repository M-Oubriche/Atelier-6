package ma.fstt.atelier6.web.jersey;

import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import ma.fstt.atelier6.dto.ProfileDTO;
import ma.fstt.atelier6.service.ProfileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Path("/profiles")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ProfileResource {

    @Autowired
    private ProfileService profileService;

    @GET
    @PreAuthorize("hasAnyRole('ADMIN', 'USER') or hasAuthority('PROFILE_READ')")
    public List<ProfileDTO> getAllProfiles() {
        return profileService.getAllProfiles();
    }

    @GET
    @Path("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER') or hasAuthority('PROFILE_READ')")
    public Response getProfileById(@PathParam("id") Long id) {
        return Response.ok(profileService.getProfileById(id)).build();
    }

    @POST
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('PROFILE_WRITE')")
    public Response createProfile(@Valid ProfileDTO dto) {
        ProfileDTO created = profileService.createProfile(dto);
        return Response.status(Response.Status.CREATED).entity(created).build();
    }

    @PUT
    @Path("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('PROFILE_WRITE')")
    public Response updateProfile(@PathParam("id") Long id, ProfileDTO dto) {
        return Response.ok(profileService.updateProfile(id, dto)).build();
    }

    @POST
    @Path("/{profileId}/permissions/{permissionId}")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('PROFILE_WRITE')")
    public Response assignPermission(
            @PathParam("profileId") Long profileId,
            @PathParam("permissionId") Long permissionId) {
        return Response.ok(profileService.assignPermissionToProfile(profileId, permissionId)).build();
    }

    @DELETE
    @Path("/{profileId}/permissions/{permissionId}")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('PROFILE_WRITE')")
    public Response removePermission(
            @PathParam("profileId") Long profileId,
            @PathParam("permissionId") Long permissionId) {
        return Response.ok(profileService.removePermissionFromProfile(profileId, permissionId)).build();
    }

    @DELETE
    @Path("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('PROFILE_WRITE')")
    public Response deleteProfile(@PathParam("id") Long id) {
        profileService.deleteProfile(id);
        return Response.noContent().build();
    }
}
