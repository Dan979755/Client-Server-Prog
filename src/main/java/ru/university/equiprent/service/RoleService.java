package ru.university.equiprent.service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ru.university.equiprent.dto.RoleRequest;
import ru.university.equiprent.dto.RoleResponse;
import ru.university.equiprent.exception.ResourceNotFoundException;
import ru.university.equiprent.mapper.RoleMapper;
import ru.university.equiprent.model.Permission;
import ru.university.equiprent.model.Role;
import ru.university.equiprent.repository.PermissionRepository;
import ru.university.equiprent.repository.RoleRepository;

@Slf4j
@Service
@RequiredArgsConstructor
public class RoleService {
    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;

    @Transactional(readOnly = true)
    public List<RoleResponse> getAll() {
        return roleRepository.findAll().stream().map(RoleMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public RoleResponse getById(Long id) {
        return RoleMapper.toResponse(getEntity(id));
    }

    @Transactional
    public RoleResponse create(RoleRequest request) {
        String title = request.title().trim().toUpperCase();
        if (roleRepository.findByTitle(title).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Роль " + title + " уже существует");
        }
        Role saved = roleRepository.save(Role.builder()
                .title(title)
                .permissions(findPermissions(request.permissionIds()))
                .build());
        log.info("Создана роль {} с правами {}", saved.getTitle(), saved.getPermissions().size());
        return RoleMapper.toResponse(saved);
    }

    @Transactional
    public RoleResponse update(Long id, RoleRequest request) {
        Role role = getEntity(id);
        role.setTitle(request.title().trim().toUpperCase());
        role.setPermissions(findPermissions(request.permissionIds()));
        log.info("Роль ID={} изменена: {} с правами {}", id, role.getTitle(), role.getPermissions().size());
        return RoleMapper.toResponse(roleRepository.save(role));
    }

    @Transactional
    public RoleResponse addPermission(Long roleId, Long permissionId) {
        Role role = getEntity(roleId);
        Permission permission = findPermission(permissionId);
        role.getPermissions().add(permission);
        log.info("Роли {} добавлено право {}", role.getTitle(), permission.getAuthority());
        return RoleMapper.toResponse(roleRepository.save(role));
    }

    @Transactional
    public RoleResponse removePermission(Long roleId, Long permissionId) {
        Role role = getEntity(roleId);
        Permission permission = findPermission(permissionId);
        role.getPermissions().remove(permission);
        log.info("У роли {} убрано право {}", role.getTitle(), permission.getAuthority());
        return RoleMapper.toResponse(roleRepository.save(role));
    }

    @Transactional
    public void delete(Long id) {
        Role role = getEntity(id);
        roleRepository.delete(role);
        log.info("Удалена роль {}", role.getTitle());
    }

    private Role getEntity(Long id) {
        return roleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Роль с ID " + id + " не найдена"));
    }

    private Permission findPermission(Long id) {
        return permissionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Право доступа с ID " + id + " не найдено"));
    }

    private Set<Permission> findPermissions(Set<Long> ids) {
        Set<Permission> permissions = new HashSet<>();
        if (ids != null) {
            for (Long id : ids) {
                permissions.add(findPermission(id));
            }
        }
        return permissions;
    }
}
