package ma.fstt.atelier6.service.impl;

import ma.fstt.atelier6.dto.DtoMapper;
import ma.fstt.atelier6.dto.ProfileDTO;
import ma.fstt.atelier6.entity.Permission;
import ma.fstt.atelier6.entity.Profile;
import ma.fstt.atelier6.entity.User;
import ma.fstt.atelier6.exception.ResourceNotFoundException;
import ma.fstt.atelier6.repository.PermissionRepository;
import ma.fstt.atelier6.repository.ProfileRepository;
import ma.fstt.atelier6.service.ProfileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ProfileServiceImpl implements ProfileService {

    @Autowired
    private ProfileRepository profileRepository;

    @Autowired
    private PermissionRepository permissionRepository;

    @Override
    public ProfileDTO createProfile(ProfileDTO dto) {
        String normalizedName = normalizeRoleName(dto.getName());
        if (profileRepository.existsByName(normalizedName)) {
            throw new IllegalArgumentException("Le profil '" + normalizedName + "' existe déjà");
        }
        Profile profile = Profile.builder()
                .name(normalizedName)
                .description(dto.getDescription())
                .build();
        return DtoMapper.toProfileDTO(profileRepository.save(profile));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProfileDTO> getAllProfiles() {
        return profileRepository.findAll().stream()
                .map(DtoMapper::toProfileDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProfileDTO getProfileById(Long id) {
        return DtoMapper.toProfileDTO(findProfileOrThrow(id));
    }

    @Override
    public ProfileDTO updateProfile(Long id, ProfileDTO dto) {
        Profile profile = findProfileOrThrow(id);
        if (dto.getName() != null && !dto.getName().isBlank()) {
            String normalizedName = normalizeRoleName(dto.getName());
            if (!normalizedName.equals(profile.getName()) && profileRepository.existsByName(normalizedName)) {
                throw new IllegalArgumentException("Le profil '" + normalizedName + "' existe déjà");
            }
            profile.setName(normalizedName);
        }
        if (dto.getDescription() != null) {
            profile.setDescription(dto.getDescription());
        }
        return DtoMapper.toProfileDTO(profileRepository.save(profile));
    }

    @Override
    public ProfileDTO assignPermissionToProfile(Long profileId, Long permissionId) {
        Profile profile = findProfileOrThrow(profileId);
        Permission permission = findPermissionOrThrow(permissionId);
        profile.getPermissions().add(permission);
        return DtoMapper.toProfileDTO(profileRepository.save(profile));
    }

    @Override
    public ProfileDTO removePermissionFromProfile(Long profileId, Long permissionId) {
        Profile profile = findProfileOrThrow(profileId);
        Permission permission = findPermissionOrThrow(permissionId);
        profile.getPermissions().remove(permission);
        return DtoMapper.toProfileDTO(profileRepository.save(profile));
    }

    @Override
    public void deleteProfile(Long id) {
        Profile profile = findProfileOrThrow(id);
        for (User user : profile.getUsers()) {
            user.getProfiles().remove(profile);
        }
        profileRepository.delete(profile);
    }

    private Profile findProfileOrThrow(Long id) {
        return profileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Profil introuvable avec id=" + id));
    }

    private Permission findPermissionOrThrow(Long id) {
        return permissionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Permission introuvable avec id=" + id));
    }

    private String normalizeRoleName(String rawName) {
        String upper = rawName.trim().toUpperCase();
        return upper.startsWith("ROLE_") ? upper : "ROLE_" + upper;
    }
}
