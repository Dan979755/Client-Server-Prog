package ru.university.equiprent.dto;

import jakarta.validation.constraints.NotNull;

// Исправление ошибочного показания (диапазон проверяется в сервисе по типу датчика)
public record SensorUpdateRequest(
    @NotNull(message = "Значение обязательно")
    Double value
) {}
