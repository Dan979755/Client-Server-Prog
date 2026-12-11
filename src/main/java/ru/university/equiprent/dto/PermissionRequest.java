package ru.university.equiprent.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

// permission — ресурс (bus, sensor, mode...), operation — read / write / delete
public record PermissionRequest(
    @NotBlank(message = "Ресурс обязателен")
    @Pattern(regexp = "^[a-z_]{2,30}$", message = "Ресурс — строчная латиница, например bus")
    String permission,

    @NotBlank(message = "Операция обязательна")
    @Pattern(regexp = "^(read|write|delete)$", message = "Операция: read, write или delete")
    String operation
) {}
