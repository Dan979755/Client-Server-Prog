package ru.university.equiprent.dto;

import ru.university.equiprent.model.SensorType;

// Показание, которое присылает датчик: POST /api/sensors
public record SensorDataRequest(
    Long busId,
    SensorType sensorType,
    Double value
) {}
