package ma.fstt.atelier6.dto;

import ma.fstt.atelier6.entity.Permission;
import ma.fstt.atelier6.entity.Profile;
import ma.fstt.atelier6.entity.User;

import java.util.Collections;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Utilitaire de conversion entre entités JPA et DTOs.
 */
public final class DtoMapper {

    private DtoMapper() {
    }

    public static PermissionDTO toPermissionDTO(Permission permission) {
        if (permission == null) {
            return null;
        }
        return PermissionDTO.builder()
                .id(permission.getId())
                .code(permission.getCode())
                .description(permission.getDescription())
                .build();
    }

    public static ProfileDTO toProfileDTO(Profile profile) {
        if (profile == null) {
            return null;
        }
        Set<PermissionDTO> permDtos = profile.getPermissions() == null
                ? Collections.emptySet()
                : profile.getPermissions().stream()
                        .map(DtoMapper::toPermissionDTO)
                        .collect(Collectors.toSet());

        return ProfileDTO.builder()
                .id(profile.getId())
                .name(profile.getName())
                .description(profile.getDescription())
                .permissions(permDtos)
                .build();
    }

    public static UserDTO toUserDTO(User user) {
        if (user == null) {
            return null;
        }
        Set<ProfileDTO> profileDtos = user.getProfiles() == null
                ? Collections.emptySet()
                : user.getProfiles().stream()
                        .map(DtoMapper::toProfileDTO)
                        .collect(Collectors.toSet());

        return UserDTO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .enabled(user.isEnabled())
                .createdAt(user.getCreatedAt())
                .profiles(profileDtos)
                .build();
    }
}
