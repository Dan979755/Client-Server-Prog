package ru.university.equiprent.dto;

import java.util.Set;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record RoleRequest(
    @NotBlank(message = "Название роли обязательно")
    @Pattern(regexp = "^[A-Za-z_]{3,30}$", message = "Название роли — латиница и _, от 3 до 30 символов")
    String title,

    Set<Long> permissionIds
) {}
