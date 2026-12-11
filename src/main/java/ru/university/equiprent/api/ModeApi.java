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
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.multipart.MultipartFile;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import ru.university.equiprent.dto.ModeRequest;
import ru.university.equiprent.dto.ModeResponse;
import ru.university.equiprent.dto.ModeSettingsRequest;
import ru.university.equiprent.dto.ModesYamlConfig;

@RequestMapping("/api")
@Tag(name = "Modes", description = "Режимы работы салона")
public interface ModeApi {
        @Operation(summary = "Список режимов")
        @GetMapping("/modes")
        public List<ModeResponse> getAll();

        @Operation(summary = "Режим по ID")
        @GetMapping("/modes/{id}")
        public ModeResponse get(@PathVariable Long id);

        @Operation(summary = "Создать режим")
        @PostMapping("/modes")
        @ResponseStatus(HttpStatus.CREATED)
        public ModeResponse create(@RequestBody @Valid ModeRequest request);

        @Operation(summary = "Изменить режим полностью")
        @PutMapping("/modes/{id}")
        public ModeResponse update(@PathVariable Long id, @RequestBody @Valid ModeRequest request);

        @Operation(summary = "Изменить настройки режима", description = "Меняются только переданные поля")
        @PutMapping("/mode/{id}/settings")
        public ModeResponse updateSettings(@PathVariable Long id, @RequestBody @Valid ModeSettingsRequest request);

        @Operation(summary = "Удалить режим", description = "Нельзя удалить режим, который используют автобусы")
        @DeleteMapping("/modes/{id}")
        public ResponseEntity<Void> delete(@PathVariable Long id);

        @Operation(summary = "Перечитать режимы из modes.yaml")
        @PostMapping("/modes/reload-yaml")
        public ModesYamlConfig.YamlSyncResult reloadYaml();

        @Operation(summary = "Добавить и обновить режимы из загруженного YAML-файла")
        @PostMapping(value = "/modes/upload-yaml", consumes = "multipart/form-data")
        public ModesYamlConfig.YamlSyncResult uploadYaml(@RequestPart("file") MultipartFile file);
}
