package ru.university.equiprent.controller;

import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import ru.university.equiprent.api.SensorApi;
import ru.university.equiprent.dto.SensorDataRequest;
import ru.university.equiprent.dto.SensorReadingResponse;
import ru.university.equiprent.service.SensorService;

@RequiredArgsConstructor
@RestController
public class SensorController implements SensorApi {
    private final SensorService sensorService;

    public SensorReadingResponse receive(SensorDataRequest request) {
        return sensorService.saveSensorReading(request);
    }
}
