package ru.university.equiprent.dto;

import java.time.LocalDateTime;

import ru.university.equiprent.model.SensorType;

public record SensorReadingResponse(
    Long id,
    Long busId,
    SensorType type,
    Double value,
    LocalDateTime timestamp
) {}
