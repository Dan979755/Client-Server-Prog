package ru.university.equiprent.dto;

import ru.university.equiprent.model.ModeType;
import ru.university.equiprent.model.MusicType;

public record ModeResponse(
    Long id,
    ModeType modeType,
    MusicType musicType,
    Double targetTemp,
    Double targetHumidity,
    Double targetCo2,
    Double targetLight
) {}
