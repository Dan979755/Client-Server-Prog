package ru.university.equiprent.dto;

import ru.university.equiprent.model.SensorType;

// Целевое значение датчика в текущем режиме
public record SensorTargetDTO(
    SensorType sensorType,
    Double value
) {}
