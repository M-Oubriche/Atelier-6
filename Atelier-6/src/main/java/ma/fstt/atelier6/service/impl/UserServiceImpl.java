package ma.fstt.atelier6.service.impl;

import ma.fstt.atelier6.dto.DtoMapper;
import ma.fstt.atelier6.dto.UserDTO;
import ma.fstt.atelier6.dto.UserInput;
import ma.fstt.atelier6.entity.Profile;
import ma.fstt.atelier6.entity.User;
import ma.fstt.atelier6.exception.ResourceNotFoundException;
import ma.fstt.atelier6.repository.ProfileRepository;
import ma.fstt.atelier6.repository.UserRepository;
import ma.fstt.atelier6.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProfileRepository profileRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    @Transactional(readOnly = true)
    public List<UserDTO> getAllUsers() {
        return userRepository.findAll().stream()
                .map(DtoMapper::toUserDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public UserDTO getUserById(Long id) {
        return DtoMapper.toUserDTO(findUserOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public UserDTO getUserByUsername(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable : " + username));
        return DtoMapper.toUserDTO(user);
    }

    @Override
    public UserDTO createUser(UserInput input) {
        if (input.getUsername() == null || input.getUsername().isBlank()) {
            throw new IllegalArgumentException("Le nom d'utilisateur est obligatoire");
        }
        if (input.getEmail() == null || input.getEmail().isBlank()) {
            throw new IllegalArgumentException("L'email est obligatoire");
        }
        if (input.getPassword() == null || input.getPassword().isBlank()) {
            throw new IllegalArgumentException("Le mot de passe est obligatoire");
        }
        if (userRepository.existsByUsername(input.getUsername())) {
            throw new IllegalArgumentException("Nom d'utilisateur déjà utilisé");
        }
        if (userRepository.existsByEmail(input.getEmail())) {
            throw new IllegalArgumentException("Email déjà utilisé");
        }

        Set<Profile> profiles = resolveProfiles(input.getProfileIds());
        User user = User.builder()
                .username(input.getUsername().trim())
                .email(input.getEmail().trim())
                .password(passwordEncoder.encode(input.getPassword()))
                .enabled(input.getEnabled() == null || input.getEnabled())
                .profiles(profiles)
                .build();

        return DtoMapper.toUserDTO(userRepository.save(user));
    }

    @Override
    public UserDTO updateUser(Long id, UserInput input) {
        User user = findUserOrThrow(id);

        if (input.getUsername() != null && !input.getUsername().isBlank()) {
            String newUsername = input.getUsername().trim();
            if (!newUsername.equals(user.getUsername()) && userRepository.existsByUsername(newUsername)) {
                throw new IllegalArgumentException("Nom d'utilisateur déjà utilisé");
            }
            user.setUsername(newUsername);
        }
        if (input.getEmail() != null && !input.getEmail().isBlank()) {
            String newEmail = input.getEmail().trim();
            if (!newEmail.equals(user.getEmail()) && userRepository.existsByEmail(newEmail)) {
                throw new IllegalArgumentException("Email déjà utilisé");
            }
            user.setEmail(newEmail);
        }
        if (input.getPassword() != null && !input.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(input.getPassword()));
        }
        if (input.getEnabled() != null) {
            user.setEnabled(input.getEnabled());
        }
        if (input.getProfileIds() != null) {
            user.setProfiles(resolveProfiles(input.getProfileIds()));
        }

        return DtoMapper.toUserDTO(userRepository.save(user));
    }

    @Override
    public UserDTO assignProfileToUser(Long userId, Long profileId) {
        User user = findUserOrThrow(userId);
        Profile profile = findProfileOrThrow(profileId);
        user.getProfiles().add(profile);
        return DtoMapper.toUserDTO(userRepository.save(user));
    }

    @Override
    public UserDTO removeProfileFromUser(Long userId, Long profileId) {
        User user = findUserOrThrow(userId);
        Profile profile = findProfileOrThrow(profileId);
        user.getProfiles().remove(profile);
        return DtoMapper.toUserDTO(userRepository.save(user));
    }

    @Override
    public boolean deleteUser(Long id) {
        User user = findUserOrThrow(id);
        userRepository.delete(user);
        return true;
    }

    private User findUserOrThrow(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable avec id=" + id));
    }

    private Profile findProfileOrThrow(Long id) {
        return profileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Profil introuvable avec id=" + id));
    }

    private Set<Profile> resolveProfiles(List<Long> profileIds) {
        Set<Profile> profiles = new HashSet<>();
        if (profileIds == null || profileIds.isEmpty()) {
            profileRepository.findByName("ROLE_USER").ifPresent(profiles::add);
        } else {
            for (Long profileId : profileIds) {
                profiles.add(findProfileOrThrow(profileId));
            }
        }
        return profiles;
    }
}
