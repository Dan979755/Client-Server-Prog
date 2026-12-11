package ru.university.equiprent.controller;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ru.university.equiprent.api.ReportApi;
import ru.university.equiprent.dto.ReportGenerationResponse;
import ru.university.equiprent.dto.ReportRequestedEvent;
import ru.university.equiprent.model.SensorType;
import ru.university.equiprent.report.TelemetryReportService;
import ru.university.equiprent.service.BusService;

@Slf4j
@RequiredArgsConstructor
@RestController
public class ReportController implements ReportApi {
    private static final MediaType XLSX = MediaType
            .parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

    private final TelemetryReportService reportService;
    private final BusService busService;
    private final ApplicationEventPublisher eventPublisher;

    @PreAuthorize("hasAuthority('REPORT:READ')")
    public ResponseEntity<byte[]> xlsx(Long busId, LocalDateTime from, LocalDateTime to, int bucketMinutes) {
        LocalDateTime periodTo = to != null ? to : LocalDateTime.now();
        LocalDateTime periodFrom = from != null ? from : periodTo.minusHours(24);
        byte[] content = reportService.generateXlsx(busId, periodFrom, periodTo, bucketMinutes);
        return file(content, "bus_" + busId + "_sensors.xlsx", XLSX);
    }

    @PreAuthorize("hasAuthority('REPORT:READ')")
    public ResponseEntity<byte[]> csv(Long busId, SensorType type, LocalDateTime from, LocalDateTime to) {
        byte[] content = reportService.generateCsv(busId, type, from, to);
        return file(content, "bus_" + busId + "_" + type + ".csv", MediaType.parseMediaType("text/csv; charset=UTF-8"));
    }

    @PreAuthorize("hasAuthority('REPORT:READ')")
    public ReportGenerationResponse generate(Long busId, LocalDateTime from, LocalDateTime to) {
        busService.getEntity(busId); // 404, если автобуса нет
        LocalDateTime periodTo = to != null ? to : LocalDateTime.now();
        LocalDateTime periodFrom = from != null ? from : periodTo.minusHours(24);
        String reportId = UUID.randomUUID().toString();
        log.info("Запрошена асинхронная генерация отчёта {} по автобусу {}", reportId, busId);
        eventPublisher.publishEvent(new ReportRequestedEvent(reportId, LocalDateTime.now(), busId, periodFrom, periodTo));
        return new ReportGenerationResponse(reportId, "IN_PROGRESS", "/api/reports/files/" + reportId);
    }

    @PreAuthorize("hasAuthority('REPORT:READ')")
    public ResponseEntity<byte[]> download(String reportId) {
        return file(reportService.loadFromFile(reportId), "report_" + reportId + ".xlsx", XLSX);
    }

    private ResponseEntity<byte[]> file(byte[] content, String fileName, MediaType type) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(fileName).build().toString())
                .contentType(type)
                .contentLength(content.length)
                .body(content);
    }
}
