package ru.university.equiprent.api;

import java.time.LocalDateTime;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import ru.university.equiprent.dto.SensorChartResponse;
import ru.university.equiprent.dto.SensorDataRequest;
import ru.university.equiprent.dto.SensorReadingResponse;
import ru.university.equiprent.dto.SensorUpdateRequest;
import ru.university.equiprent.model.SensorType;

@RequestMapping("/api/sensors")
@Tag(name = "Sensors", description = "Показания датчиков салона")
public interface SensorApi {
        @Operation(summary = "Данные с датчика", description = "Сохраняет показание и пересчитывает состояние устройств салона")
        @PostMapping
        @ResponseStatus(HttpStatus.CREATED)
        public SensorReadingResponse receive(@RequestBody @Valid SensorDataRequest request);

        @Operation(summary = "Список показаний", description = "Фильтр по автобусу и типу датчика, новые сверху")
        @GetMapping
        public Page<SensorReadingResponse> getAll(
                        @RequestParam(required = false) Long busId,
                        @RequestParam(required = false) SensorType type,
                        @ParameterObject @PageableDefault(page = 0, size = 20, sort = "timestamp", direction = Sort.Direction.DESC) Pageable pageable);

        @Operation(summary = "Данные для графика по датчику",
                        description = "Показания за период (по умолчанию 24 часа), усреднённые по интервалам bucketMinutes, плюс мин/макс/среднее и цель режима")
        @GetMapping("/chart")
        public SensorChartResponse chart(@RequestParam Long busId, @RequestParam SensorType type,
                        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
                        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
                        @RequestParam(defaultValue = "10") int bucketMinutes);

        @Operation(summary = "Показание по ID")
        @GetMapping("/{id}")
        public SensorReadingResponse get(@PathVariable Long id);

        @Operation(summary = "Исправить показание")
        @PutMapping("/{id}")
        public SensorReadingResponse update(@PathVariable Long id, @RequestBody @Valid SensorUpdateRequest request);

        @Operation(summary = "Удалить показание")
        @DeleteMapping("/{id}")
        public ResponseEntity<Void> delete(@PathVariable Long id);
}
