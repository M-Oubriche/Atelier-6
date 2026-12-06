package ma.fstt.atelier6.config;

import ma.fstt.atelier6.web.jersey.AuthResource;
import ma.fstt.atelier6.web.jersey.JerseyExceptionMappers;
import ma.fstt.atelier6.web.jersey.PermissionResource;
import ma.fstt.atelier6.web.jersey.ProfileResource;
import org.glassfish.jersey.server.ResourceConfig;
import org.springframework.stereotype.Component;

@Component
public class JerseyConfig extends ResourceConfig {

    public JerseyConfig() {
        register(AuthResource.class);
        register(ProfileResource.class);
        register(PermissionResource.class);
        register(JerseyExceptionMappers.NotFoundMapper.class);
        register(JerseyExceptionMappers.BadRequestMapper.class);
        register(JerseyExceptionMappers.AuthMapper.class);
        register(JerseyExceptionMappers.AccessDeniedMapper.class);
    }
}
