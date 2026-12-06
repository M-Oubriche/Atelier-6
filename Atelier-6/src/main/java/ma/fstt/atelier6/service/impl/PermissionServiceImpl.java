package ma.fstt.atelier6.service.impl;

import ma.fstt.atelier6.dto.DtoMapper;
import ma.fstt.atelier6.dto.PermissionDTO;
import ma.fstt.atelier6.entity.Permission;
import ma.fstt.atelier6.entity.Profile;
import ma.fstt.atelier6.exception.ResourceNotFoundException;
import ma.fstt.atelier6.repository.PermissionRepository;
import ma.fstt.atelier6.service.PermissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class PermissionServiceImpl implements PermissionService {

    @Autowired
    private PermissionRepository permissionRepository;

    @Override
    public PermissionDTO createPermission(PermissionDTO dto) {
        if (permissionRepository.existsByCode(dto.getCode())) {
            throw new IllegalArgumentException("Une permission avec le code '" + dto.getCode() + "' existe déjà");
        }
        Permission permission = Permission.builder()
                .code(dto.getCode().trim().toUpperCase())
                .description(dto.getDescription())
                .build();
        return DtoMapper.toPermissionDTO(permissionRepository.save(permission));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PermissionDTO> getAllPermissions() {
        return permissionRepository.findAll().stream()
                .map(DtoMapper::toPermissionDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PermissionDTO getPermissionById(Long id) {
        Permission permission = findOrThrow(id);
        return DtoMapper.toPermissionDTO(permission);
    }

    @Override
    public PermissionDTO updatePermission(Long id, PermissionDTO dto) {
        Permission permission = findOrThrow(id);
        if (dto.getCode() != null && !dto.getCode().isBlank()) {
            String normalized = dto.getCode().trim().toUpperCase();
            if (!normalized.equals(permission.getCode()) && permissionRepository.existsByCode(normalized)) {
                throw new IllegalArgumentException("Une permission avec le code '" + normalized + "' existe déjà");
            }
            permission.setCode(normalized);
        }
        if (dto.getDescription() != null) {
            permission.setDescription(dto.getDescription());
        }
        return DtoMapper.toPermissionDTO(permissionRepository.save(permission));
    }

    @Override
    public void deletePermission(Long id) {
        Permission permission = findOrThrow(id);
        for (Profile profile : permission.getProfiles()) {
            profile.getPermissions().remove(permission);
        }
        permissionRepository.delete(permission);
    }

    private Permission findOrThrow(Long id) {
        return permissionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Permission introuvable avec id=" + id));
    }
}
