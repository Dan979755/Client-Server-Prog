package ru.university.equiprent.api;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import ru.university.equiprent.dto.UserDto;
import ru.university.equiprent.dto.UserResponse;

@RequestMapping("/api/users")
@Tag(name = "Users", description = "Пользователи системы")
public interface UserApi {
        @Operation(summary = "Список пользователей")
        @GetMapping
        public List<UserResponse> getAll();

        @Operation(summary = "Пользователь по ID")
        @GetMapping("/{id}")
        public UserResponse get(@PathVariable Long id);

        @Operation(summary = "Создать пользователя", description = "role — названия ролей, например [\"USER\"]; id и permissions не нужны")
        @PostMapping
        @ResponseStatus(HttpStatus.CREATED)
        public UserResponse create(@RequestBody @Valid UserDto request);

        @Operation(summary = "Изменить пользователя", description = "Если password пустой — пароль не меняется")
        @PutMapping("/{id}")
        public UserResponse update(@PathVariable Long id, @RequestBody @Valid UserDto request);

        @Operation(summary = "Удалить пользователя")
        @DeleteMapping("/{id}")
        public ResponseEntity<Void> delete(@PathVariable Long id);
}
