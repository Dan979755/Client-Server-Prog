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
import ru.university.equiprent.dto.PermissionRequest;
import ru.university.equiprent.dto.PermissionResponse;

@RequestMapping("/api/permissions")
@Tag(name = "Permissions", description = "Права доступа")
public interface PermissionApi {
        @Operation(summary = "Список прав")
        @GetMapping
        public List<PermissionResponse> getAll();

        @Operation(summary = "Право по ID")
        @GetMapping("/{id}")
        public PermissionResponse get(@PathVariable Long id);

        @Operation(summary = "Создать право")
        @PostMapping
        @ResponseStatus(HttpStatus.CREATED)
        public PermissionResponse create(@RequestBody @Valid PermissionRequest request);

        @Operation(summary = "Изменить право")
        @PutMapping("/{id}")
        public PermissionResponse update(@PathVariable Long id, @RequestBody @Valid PermissionRequest request);

        @Operation(summary = "Удалить право (убирается и из всех ролей)")
        @DeleteMapping("/{id}")
        public ResponseEntity<Void> delete(@PathVariable Long id);
}
