package ru.university.equiprent.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import ru.university.equiprent.model.SensorType;
import ru.university.equiprent.validation.ValidSensorValue;

// Показание, которое присылает датчик: POST /api/sensors
@ValidSensorValue
public record SensorDataRequest(
    @NotNull(message = "ID автобуса обязателен")
    @Positive(message = "ID автобуса должен быть положительным")
    Long busId,

    @NotNull(message = "Тип датчика обязателен")
    SensorType sensorType,

    @NotNull(message = "Значение датчика обязательно")
    Double value
) {}
