package ru.university.equiprent.api;

import java.time.LocalDateTime;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import ru.university.equiprent.dto.ReportGenerationResponse;
import ru.university.equiprent.model.SensorType;

@RequestMapping("/api/reports")
@Tag(name = "Reports", description = "Экспорт отчётов по датчикам")
public interface ReportApi {
        @Operation(summary = "XLSX с графиками по всем датчикам",
                        description = "Лист «Сводка» и по листу с графиком на каждый датчик. Период по умолчанию — последние 24 часа")
        @GetMapping("/sensors.xlsx")
        public ResponseEntity<byte[]> xlsx(@RequestParam Long busId,
                        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
                        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
                        @RequestParam(defaultValue = "10") int bucketMinutes);

        @Operation(summary = "CSV с показаниями одного датчика")
        @GetMapping("/telemetry.csv")
        public ResponseEntity<byte[]> csv(@RequestParam Long busId, @RequestParam SensorType type,
                        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
                        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to);

        @Operation(summary = "Сформировать XLSX асинхронно",
                        description = "Сразу возвращает ID отчёта; о готовности сообщит SSE-лента /api/notifications/stream")
        @PostMapping("/generate")
        public ReportGenerationResponse generate(@RequestParam Long busId,
                        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
                        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to);

        @Operation(summary = "Скачать асинхронно сформированный отчёт")
        @GetMapping("/files/{reportId}")
        public ResponseEntity<byte[]> download(@PathVariable String reportId);
}
