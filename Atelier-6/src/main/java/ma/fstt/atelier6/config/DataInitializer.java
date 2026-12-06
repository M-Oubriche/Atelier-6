package ma.fstt.atelier6.config;

import ma.fstt.atelier6.entity.Permission;
import ma.fstt.atelier6.entity.Profile;
import ma.fstt.atelier6.entity.User;
import ma.fstt.atelier6.repository.PermissionRepository;
import ma.fstt.atelier6.repository.ProfileRepository;
import ma.fstt.atelier6.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

/**
 * Initialise les droits, profils par défaut et un compte administrateur au démarrage.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private PermissionRepository permissionRepository;

    @Autowired
    private ProfileRepository profileRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        Permission userRead = getOrCreatePermission("USER_READ", "Consulter les utilisateurs");
        Permission userWrite = getOrCreatePermission("USER_WRITE", "Créer, modifier ou supprimer des utilisateurs");
        Permission profileRead = getOrCreatePermission("PROFILE_READ", "Consulter les profils et droits");
        Permission profileWrite = getOrCreatePermission("PROFILE_WRITE", "Gérer les profils et attribuer des droits");

        Profile adminProfile = profileRepository.findByName("ROLE_ADMIN").orElseGet(() ->
                profileRepository.save(Profile.builder()
                        .name("ROLE_ADMIN")
                        .description("Administrateur système avec tous les droits")
                        .permissions(Set.of(userRead, userWrite, profileRead, profileWrite))
                        .build())
        );

        profileRepository.findByName("ROLE_USER").orElseGet(() ->
                profileRepository.save(Profile.builder()
                        .name("ROLE_USER")
                        .description("Utilisateur standard avec droits de lecture")
                        .permissions(Set.of(userRead, profileRead))
                        .build())
        );

        if (!userRepository.existsByUsername("admin")) {
            userRepository.save(User.builder()
                    .username("admin")
                    .email("admin@fstt.ac.ma")
                    .password(passwordEncoder.encode("admin123"))
                    .enabled(true)
                    .profiles(Set.of(adminProfile))
                    .build());
        }
    }

    private Permission getOrCreatePermission(String code, String description) {
        return permissionRepository.findByCode(code).orElseGet(() ->
                permissionRepository.save(Permission.builder()
                        .code(code)
                        .description(description)
                        .build())
        );
    }
}
