package ru.university.equiprent.mapper;

import java.util.stream.Collectors;

import ru.university.equiprent.dto.PermissionResponse;
import ru.university.equiprent.dto.RoleResponse;
import ru.university.equiprent.model.Permission;
import ru.university.equiprent.model.Role;

public class RoleMapper {

    private RoleMapper() {
    }

    public static RoleResponse toResponse(Role role) {
        return new RoleResponse(
                role.getId(),
                role.getTitle(),
                role.getPermissions().stream().map(Permission::getAuthority).collect(Collectors.toSet()));
    }

    public static PermissionResponse toResponse(Permission permission) {
        return new PermissionResponse(
                permission.getId(),
                permission.getPermission(),
                permission.getOperation(),
                permission.getAuthority());
    }
}
