package ru.university.equiprent.dto;

public record PermissionResponse(
    Long id,
    String permission,
    String operation,
    String authority
) {}
