package ru.university.equiprent.api;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import ru.university.equiprent.dto.ModeResponse;
import ru.university.equiprent.dto.ModeSettingsRequest;

@RequestMapping("/api")
@Tag(name = "Modes", description = "Режимы работы салона")
public interface ModeApi {
        @Operation(summary = "Список режимов")
        @GetMapping("/modes")
        public List<ModeResponse> getAll();

        @Operation(summary = "Изменить настройки режима", description = "Меняются только переданные поля")
        @PutMapping("/mode/{id}/settings")
        public ModeResponse updateSettings(@PathVariable Long id, @RequestBody ModeSettingsRequest request);
}
