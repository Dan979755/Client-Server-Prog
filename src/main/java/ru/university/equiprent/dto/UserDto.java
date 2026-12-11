package ru.university.equiprent.dto;

import java.io.Serializable;
import java.util.Set;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserDto(
                Long id,
                @NotBlank(message = "Логин обязателен")
                @Size(min = 3, max = 50, message = "Логин — от 3 до 50 символов")
                String username,
                String password,
                Set<String> role,
                Set<String> permissions) implements Serializable {
}
