package ma.fstt.atelier6.web.jersey;

import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import ma.fstt.atelier6.dto.JwtResponse;
import ma.fstt.atelier6.dto.LoginRequest;
import ma.fstt.atelier6.dto.RegisterRequest;
import ma.fstt.atelier6.dto.UserDTO;
import ma.fstt.atelier6.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@Path("/auth")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AuthResource {

    @Autowired
    private AuthService authService;

    @POST
    @Path("/login")
    public Response login(@Valid LoginRequest request) {
        JwtResponse jwtResponse = authService.login(request);
        return Response.ok(jwtResponse).build();
    }

    @POST
    @Path("/register")
    public Response register(@Valid RegisterRequest request) {
        UserDTO created = authService.register(request);
        return Response.status(Response.Status.CREATED).entity(created).build();
    }
}
