package ru.university.equiprent.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import ru.university.equiprent.api.PermissionApi;
import ru.university.equiprent.dto.PermissionRequest;
import ru.university.equiprent.dto.PermissionResponse;
import ru.university.equiprent.service.PermissionService;

@RequiredArgsConstructor
@RestController
public class PermissionController implements PermissionApi {
    private final PermissionService permissionService;

    @PreAuthorize("hasAuthority('PERMISSION:READ')")
    public List<PermissionResponse> getAll() {
        return permissionService.getAll();
    }

    @PreAuthorize("hasAuthority('PERMISSION:READ')")
    public PermissionResponse get(Long id) {
        return permissionService.getById(id);
    }

    @PreAuthorize("hasAuthority('PERMISSION:WRITE')")
    public PermissionResponse create(PermissionRequest request) {
        return permissionService.create(request);
    }

    @PreAuthorize("hasAuthority('PERMISSION:WRITE')")
    public PermissionResponse update(Long id, PermissionRequest request) {
        return permissionService.update(id, request);
    }

    @PreAuthorize("hasAuthority('PERMISSION:DELETE')")
    public ResponseEntity<Void> delete(Long id) {
        permissionService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
