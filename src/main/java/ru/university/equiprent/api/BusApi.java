package ru.university.equiprent.api;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.multipart.MultipartFile;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import ru.university.equiprent.dto.BusRequest;
import ru.university.equiprent.dto.BusResponse;
import ru.university.equiprent.dto.CsvImportResult;
import ru.university.equiprent.model.ModeType;

@RequestMapping("/api/buses")
@Tag(name = "Buses", description = "Автобусы")
public interface BusApi {
        @Operation(summary = "Список автобусов")
        @GetMapping
        public Page<BusResponse> getAll(
                        @ParameterObject @PageableDefault(page = 0, size = 10, sort = "id") Pageable pageable);

        @Operation(summary = "Автобус по ID")
        @GetMapping("/{id}")
        public BusResponse get(@PathVariable Long id);

        @Operation(summary = "Добавить автобус", description = "Если режим не указан — назначается AUTO")
        @PostMapping
        @ResponseStatus(HttpStatus.CREATED)
        public BusResponse create(@RequestBody @Valid BusRequest request);

        @Operation(summary = "Изменить автобус")
        @PutMapping("/{id}")
        public BusResponse update(@PathVariable Long id, @RequestBody @Valid BusRequest request);

        @Operation(summary = "Переключить режим салона")
        @PatchMapping("/{id}/mode")
        public BusResponse switchMode(@PathVariable Long id, @RequestParam ModeType modeType);

        @Operation(summary = "Удалить автобус вместе с показаниями датчиков")
        @DeleteMapping("/{id}")
        public ResponseEntity<Void> delete(@PathVariable Long id);

        @Operation(summary = "Загрузить автобусы из CSV", description = "Формат строки: model,location[,modeType]")
        @PostMapping(value = "/import", consumes = "multipart/form-data")
        public CsvImportResult importCsv(@RequestPart("file") MultipartFile file);
}
