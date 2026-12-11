package ru.university.equiprent.dto;

import java.util.Set;

public record RoleResponse(
    Long id,
    String title,
    Set<String> permissions
) {}
