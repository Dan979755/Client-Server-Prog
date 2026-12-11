package ru.university.equiprent.dto;

import java.time.LocalDateTime;
import java.util.List;

import ru.university.equiprent.model.ModeType;
import ru.university.equiprent.model.MusicType;
import ru.university.equiprent.model.SensorType;

// Ответ GET /api/cabin/status: последние показания, цели режима и состояние устройств
public record CabinStatusResponse(
    Long busId,
    String busModel,
    String location,
    Long modeId,
    ModeType activeMode,
    MusicType currentMusic,
    List<SensorReadingDto> sensors,
    List<SensorTargetDTO> targets,
    List<ActuatorStateDto> actuators,
    LocalDateTime generatedAt
) {
    public record SensorReadingDto(
        SensorType type,
        Double currentValue,
        Double targetValue,
        LocalDateTime timestamp
    ) {}
}
