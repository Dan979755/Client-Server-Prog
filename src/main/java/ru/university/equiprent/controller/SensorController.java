package ru.university.equiprent.controller;

import java.time.LocalDateTime;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import ru.university.equiprent.api.SensorApi;
import ru.university.equiprent.dto.SensorChartResponse;
import ru.university.equiprent.dto.SensorDataRequest;
import ru.university.equiprent.dto.SensorReadingResponse;
import ru.university.equiprent.dto.SensorUpdateRequest;
import ru.university.equiprent.model.SensorType;
import ru.university.equiprent.service.SensorChartService;
import ru.university.equiprent.service.SensorService;

@RequiredArgsConstructor
@RestController
public class SensorController implements SensorApi {
    private final SensorService sensorService;
    private final SensorChartService sensorChartService;

    @PreAuthorize("hasAuthority('SENSOR:WRITE')")
    public SensorReadingResponse receive(SensorDataRequest request) {
        return sensorService.saveSensorReading(request);
    }

    @PreAuthorize("hasAuthority('SENSOR:READ')")
    public Page<SensorReadingResponse> getAll(Long busId, SensorType type, Pageable pageable) {
        return sensorService.search(busId, type, pageable);
    }

    @PreAuthorize("hasAuthority('SENSOR:READ')")
    public SensorChartResponse chart(Long busId, SensorType type, LocalDateTime from, LocalDateTime to, int bucketMinutes) {
        return sensorChartService.chart(busId, type, from, to, bucketMinutes);
    }

    @PreAuthorize("hasAuthority('SENSOR:READ')")
    public SensorReadingResponse get(Long id) {
        return sensorService.getById(id);
    }

    @PreAuthorize("hasAuthority('SENSOR:WRITE')")
    public SensorReadingResponse update(Long id, SensorUpdateRequest request) {
        return sensorService.update(id, request);
    }

    @PreAuthorize("hasAuthority('SENSOR:DELETE')")
    public ResponseEntity<Void> delete(Long id) {
        sensorService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
