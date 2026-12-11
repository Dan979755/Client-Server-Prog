package ru.university.equiprent.dto;

import ru.university.equiprent.model.ModeType;

public record BusResponse(
    Long id,
    String model,
    String location,
    Long modeId,
    ModeType modeType
) {}
