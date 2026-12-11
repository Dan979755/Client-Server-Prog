package ru.university.equiprent.dto;

import java.util.Set;

// Пользователь без пароля — для ответов API
public record UserResponse(
    Long id,
    String username,
    Set<String> roles,
    Set<String> permissions
) {
    public static UserResponse from(UserDto dto) {
        return new UserResponse(dto.id(), dto.username(), dto.role(), dto.permissions());
    }
}
