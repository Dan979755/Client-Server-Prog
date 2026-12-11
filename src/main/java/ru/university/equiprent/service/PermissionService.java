package ru.university.equiprent.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ru.university.equiprent.dto.PermissionRequest;
import ru.university.equiprent.dto.PermissionResponse;
import ru.university.equiprent.exception.ResourceNotFoundException;
import ru.university.equiprent.mapper.RoleMapper;
import ru.university.equiprent.model.Permission;
import ru.university.equiprent.repository.PermissionRepository;
import ru.university.equiprent.repository.RoleRepository;

@Slf4j
@Service
@RequiredArgsConstructor
public class PermissionService {
    private final PermissionRepository permissionRepository;
    private final RoleRepository roleRepository;

    @Transactional(readOnly = true)
    public List<PermissionResponse> getAll() {
        return permissionRepository.findAll().stream().map(RoleMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public PermissionResponse getById(Long id) {
        return RoleMapper.toResponse(getEntity(id));
    }

    @Transactional
    public PermissionResponse create(PermissionRequest request) {
        String resource = request.permission().trim().toLowerCase();
        String operation = request.operation().trim().toLowerCase();
        if (permissionRepository.findByPermissionAndOperation(resource, operation).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Право " + resource + ":" + operation + " уже существует");
        }
        Permission saved = permissionRepository.save(
                Permission.builder().permission(resource).operation(operation).build());
        log.info("Создано право {}", saved.getAuthority());
        return RoleMapper.toResponse(saved);
    }

    @Transactional
    public PermissionResponse update(Long id, PermissionRequest request) {
        Permission permission = getEntity(id);
        String old = permission.getAuthority();
        permission.setPermission(request.permission().trim().toLowerCase());
        permission.setOperation(request.operation().trim().toLowerCase());
        Permission saved = permissionRepository.save(permission);
        log.info("Право {} изменено на {}", old, saved.getAuthority());
        return RoleMapper.toResponse(saved);
    }

    @Transactional
    public void delete(Long id) {
        Permission permission = getEntity(id);
        // сначала убираем право из всех ролей
        roleRepository.findAll().forEach(role -> {
            if (role.getPermissions().remove(permission)) {
                roleRepository.save(role);
            }
        });
        permissionRepository.delete(permission);
        log.info("Удалено право {}", permission.getAuthority());
    }

    public Permission getEntity(Long id) {
        return permissionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Право доступа с ID " + id + " не найдено"));
    }
}
