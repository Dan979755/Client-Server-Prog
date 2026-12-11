package ru.university.equiprent.dto;

import java.util.List;

import ru.university.equiprent.model.ModeType;
import ru.university.equiprent.model.MusicType;

// Структура файла modes.yaml
public record ModesYamlConfig(
    List<ModeYamlItem> modes
) {
    public record ModeYamlItem(
        ModeType modeType,
        MusicType musicType,
        Double targetTemp,
        Double targetHumidity,
        Double targetCo2,
        Double targetLight
    ) {}

    public record YamlSyncResult(
        int addedCount,
        int updatedCount,
        String message
    ) {}
}
