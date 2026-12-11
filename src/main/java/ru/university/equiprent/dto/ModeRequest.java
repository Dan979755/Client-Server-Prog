package ru.university.equiprent.dto;

import jakarta.validation.constraints.NotNull;
import ru.university.equiprent.model.ModeType;
import ru.university.equiprent.model.MusicType;
import ru.university.equiprent.validation.ModeTargets;
import ru.university.equiprent.validation.ValidModeTargets;

// Создание и полное изменение режима
@ValidModeTargets
public record ModeRequest(
    @NotNull(message = "Тип режима обязателен")
    ModeType modeType,

    MusicType musicType,

    @NotNull(message = "Целевая температура обязательна")
    Double targetTemp,

    @NotNull(message = "Целевая влажность обязательна")
    Double targetHumidity,

    @NotNull(message = "Целевой CO2 обязателен")
    Double targetCo2,

    @NotNull(message = "Целевая освещённость обязательна")
    Double targetLight
) implements ModeTargets {}
