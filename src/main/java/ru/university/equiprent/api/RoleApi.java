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
import ru.university.equiprent.dto.RoleRequest;
import ru.university.equiprent.dto.RoleResponse;

@RequestMapping("/api/roles")
@Tag(name = "Roles", description = "Роли и их права")
public interface RoleApi {
        @Operation(summary = "Список ролей")
        @GetMapping
        public List<RoleResponse> getAll();

        @Operation(summary = "Роль по ID")
        @GetMapping("/{id}")
        public RoleResponse get(@PathVariable Long id);

        @Operation(summary = "Создать роль")
        @PostMapping
        @ResponseStatus(HttpStatus.CREATED)
        public RoleResponse create(@RequestBody @Valid RoleRequest request);

        @Operation(summary = "Изменить роль")
        @PutMapping("/{id}")
        public RoleResponse update(@PathVariable Long id, @RequestBody @Valid RoleRequest request);

        @Operation(summary = "Добавить право роли")
        @PostMapping("/{id}/permissions/{permissionId}")
        public RoleResponse addPermission(@PathVariable Long id, @PathVariable Long permissionId);

        @Operation(summary = "Убрать право у роли")
        @DeleteMapping("/{id}/permissions/{permissionId}")
        public RoleResponse removePermission(@PathVariable Long id, @PathVariable Long permissionId);

        @Operation(summary = "Удалить роль")
        @DeleteMapping("/{id}")
        public ResponseEntity<Void> delete(@PathVariable Long id);
}
