package ru.university.equiprent.dto;

import ru.university.equiprent.model.ModeType;

public record BusRequest(
    String model,
    String location,
    // Если не указан — AUTO
    ModeType modeType
) {}
