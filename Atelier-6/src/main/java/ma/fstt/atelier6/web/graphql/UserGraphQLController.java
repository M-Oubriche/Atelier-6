package ma.fstt.atelier6.web.graphql;

import ma.fstt.atelier6.dto.UserDTO;
import ma.fstt.atelier6.dto.UserInput;
import ma.fstt.atelier6.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;

import java.util.List;

@Controller
public class UserGraphQLController {

    @Autowired
    private UserService userService;

    @QueryMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'USER') or hasAuthority('USER_READ')")
    public List<UserDTO> users() {
        return userService.getAllUsers();
    }

    @QueryMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'USER') or hasAuthority('USER_READ')")
    public UserDTO userById(@Argument Long id) {
        return userService.getUserById(id);
    }

    @QueryMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'USER') or hasAuthority('USER_READ')")
    public UserDTO userByUsername(@Argument String username) {
        return userService.getUserByUsername(username);
    }

    @MutationMapping
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('USER_WRITE')")
    public UserDTO createUser(@Argument UserInput input) {
        return userService.createUser(input);
    }

    @MutationMapping
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('USER_WRITE')")
    public UserDTO updateUser(@Argument Long id, @Argument UserInput input) {
        return userService.updateUser(id, input);
    }

    @MutationMapping
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('USER_WRITE')")
    public UserDTO assignProfileToUser(@Argument Long userId, @Argument Long profileId) {
        return userService.assignProfileToUser(userId, profileId);
    }

    @MutationMapping
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('USER_WRITE')")
    public UserDTO removeProfileFromUser(@Argument Long userId, @Argument Long profileId) {
        return userService.removeProfileFromUser(userId, profileId);
    }

    @MutationMapping
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('USER_WRITE')")
    public boolean deleteUser(@Argument Long id) {
        return userService.deleteUser(id);
    }
}
