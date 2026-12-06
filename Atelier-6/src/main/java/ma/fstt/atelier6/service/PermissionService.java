package ma.fstt.atelier6.service;

import ma.fstt.atelier6.dto.PermissionDTO;

import java.util.List;

public interface PermissionService {
    PermissionDTO createPermission(PermissionDTO dto);
    List<PermissionDTO> getAllPermissions();
    PermissionDTO getPermissionById(Long id);
    PermissionDTO updatePermission(Long id, PermissionDTO dto);
    void deletePermission(Long id);
}
