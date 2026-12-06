package ma.fstt.atelier6.service;

import ma.fstt.atelier6.dto.ProfileDTO;

import java.util.List;

public interface ProfileService {
    ProfileDTO createProfile(ProfileDTO dto);
    List<ProfileDTO> getAllProfiles();
    ProfileDTO getProfileById(Long id);
    ProfileDTO updateProfile(Long id, ProfileDTO dto);
    ProfileDTO assignPermissionToProfile(Long profileId, Long permissionId);
    ProfileDTO removePermissionFromProfile(Long profileId, Long permissionId);
    void deleteProfile(Long id);
}
