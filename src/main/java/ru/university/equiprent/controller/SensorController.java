package ru.university.equiprent.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import ru.university.equiprent.api.SensorApi;
import ru.university.equiprent.dto.SensorDataRequest;
import ru.university.equiprent.dto.SensorReadingResponse;
import ru.university.equiprent.dto.SensorUpdateRequest;
import ru.university.equiprent.model.SensorType;
import ru.university.equiprent.service.SensorService;

@RequiredArgsConstructor
@RestController
public class SensorController implements SensorApi {
    private final SensorService sensorService;

    public SensorReadingResponse receive(SensorDataRequest request) {
        return sensorService.saveSensorReading(request);
    }

    public Page<SensorReadingResponse> getAll(Long busId, SensorType type, Pageable pageable) {
        return sensorService.search(busId, type, pageable);
    }

    public SensorReadingResponse get(Long id) {
        return sensorService.getById(id);
    }

    public SensorReadingResponse update(Long id, SensorUpdateRequest request) {
        return sensorService.update(id, request);
    }

    public ResponseEntity<Void> delete(Long id) {
        sensorService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
