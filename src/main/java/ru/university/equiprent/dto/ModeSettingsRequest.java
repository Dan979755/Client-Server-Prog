package ru.university.equiprent.dto;

import ru.university.equiprent.model.MusicType;

// PUT /api/mode/{id}/settings — меняются только переданные (не null) поля
public record ModeSettingsRequest(
    MusicType musicType,
    Double targetTemp,
    Double targetHumidity,
    Double targetCo2,
    Double targetLight
) {}
