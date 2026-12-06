package ma.fstt.atelier6.web.jersey;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import ma.fstt.atelier6.exception.ResourceNotFoundException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;

import java.util.Map;

/**
 * Mappers d'exceptions centralisés pour les endpoints REST Jersey.
 */
public final class JerseyExceptionMappers {

    private JerseyExceptionMappers() {
    }

    private static Response jsonError(Response.Status status, String message) {
        return Response.status(status)
                .type(MediaType.APPLICATION_JSON)
                .entity(Map.of("error", message != null ? message : status.getReasonPhrase()))
                .build();
    }

    @Provider
    public static class NotFoundMapper implements ExceptionMapper<ResourceNotFoundException> {
        @Override
        public Response toResponse(ResourceNotFoundException ex) {
            return jsonError(Response.Status.NOT_FOUND, ex.getMessage());
        }
    }

    @Provider
    public static class BadRequestMapper implements ExceptionMapper<IllegalArgumentException> {
        @Override
        public Response toResponse(IllegalArgumentException ex) {
            return jsonError(Response.Status.BAD_REQUEST, ex.getMessage());
        }
    }

    @Provider
    public static class AuthMapper implements ExceptionMapper<AuthenticationException> {
        @Override
        public Response toResponse(AuthenticationException ex) {
            return jsonError(Response.Status.UNAUTHORIZED, "Identifiants invalides");
        }
    }

    @Provider
    public static class AccessDeniedMapper implements ExceptionMapper<AccessDeniedException> {
        @Override
        public Response toResponse(AccessDeniedException ex) {
            return jsonError(Response.Status.FORBIDDEN, "Accès refusé : privilèges insuffisants");
        }
    }
}
