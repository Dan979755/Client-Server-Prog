package ru.university.equiprent.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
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

    @PreAuthorize("hasAuthority('ROLE:READ')")
    public List<RoleResponse> getAll() {
        return roleService.getAll();
    }

    @PreAuthorize("hasAuthority('ROLE:READ')")
    public RoleResponse get(Long id) {
        return roleService.getById(id);
    }

    @PreAuthorize("hasAuthority('ROLE:WRITE')")
    public RoleResponse create(RoleRequest request) {
        return roleService.create(request);
    }

    @PreAuthorize("hasAuthority('ROLE:WRITE')")
    public RoleResponse update(Long id, RoleRequest request) {
        return roleService.update(id, request);
    }

    @PreAuthorize("hasAuthority('ROLE:WRITE')")
    public RoleResponse addPermission(Long id, Long permissionId) {
        return roleService.addPermission(id, permissionId);
    }

    @PreAuthorize("hasAuthority('ROLE:WRITE')")
    public RoleResponse removePermission(Long id, Long permissionId) {
        return roleService.removePermission(id, permissionId);
    }

    @PreAuthorize("hasAuthority('ROLE:DELETE')")
    public ResponseEntity<Void> delete(Long id) {
        roleService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
