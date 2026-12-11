package ru.university.equiprent.api;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import ru.university.equiprent.dto.SensorDataRequest;
import ru.university.equiprent.dto.SensorReadingResponse;

@RequestMapping("/api/sensors")
@Tag(name = "Sensors", description = "Показания датчиков салона")
public interface SensorApi {
        @Operation(summary = "Данные с датчика", description = "Сохраняет показание и пересчитывает состояние устройств салона")
        @PostMapping
        @ResponseStatus(HttpStatus.CREATED)
        public SensorReadingResponse receive(@RequestBody SensorDataRequest request);
}
