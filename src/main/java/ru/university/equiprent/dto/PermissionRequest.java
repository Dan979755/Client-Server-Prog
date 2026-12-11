package ru.university.equiprent.dto;

// permission — ресурс (bus, sensor, mode...), operation — read / write / delete
public record PermissionRequest(
    String permission,
    String operation
) {}
