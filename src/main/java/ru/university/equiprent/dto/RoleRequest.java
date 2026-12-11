package ru.university.equiprent.dto;

import java.util.Set;

public record RoleRequest(
    String title,
    Set<Long> permissionIds
) {}
