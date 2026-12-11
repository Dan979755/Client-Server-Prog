package ru.university.equiprent.dto;

import ru.university.equiprent.model.MusicType;
import ru.university.equiprent.validation.ModeTargets;
import ru.university.equiprent.validation.ValidModeTargets;

// PUT /api/mode/{id}/settings — меняются только переданные (не null) поля
@ValidModeTargets
public record ModeSettingsRequest(
    MusicType musicType,
    Double targetTemp,
    Double targetHumidity,
    Double targetCo2,
    Double targetLight
) implements ModeTargets {}
