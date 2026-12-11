package ru.university.equiprent.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import ru.university.equiprent.api.RoleApi;
import ru.university.equiprent.dto.RoleRequest;
import ru.university.equiprent.dto.RoleResponse;
import ru.university.equiprent.service.RoleService;

@RequiredArgsConstructor
@RestController
public class RoleController implements RoleApi {
    private final RoleService roleService;

    public List<RoleResponse> getAll() {
        return roleService.getAll();
    }

    public RoleResponse get(Long id) {
        return roleService.getById(id);
    }

    public RoleResponse create(RoleRequest request) {
        return roleService.create(request);
    }

    public RoleResponse update(Long id, RoleRequest request) {
        return roleService.update(id, request);
    }

    public RoleResponse addPermission(Long id, Long permissionId) {
        return roleService.addPermission(id, permissionId);
    }

    public RoleResponse removePermission(Long id, Long permissionId) {
        return roleService.removePermission(id, permissionId);
    }

    public ResponseEntity<Void> delete(Long id) {
        roleService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
