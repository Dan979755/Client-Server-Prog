package ru.university.equiprent.mapper;

import ru.university.equiprent.dto.SensorReadingResponse;
import ru.university.equiprent.model.Sensor;

public class SensorMapper {

    private SensorMapper() {
    }

    public static SensorReadingResponse toResponse(Sensor sensor) {
        return new SensorReadingResponse(
                sensor.getId(),
                sensor.getBus().getId(),
                sensor.getType(),
                sensor.getValue(),
                sensor.getTimestamp());
    }
}
