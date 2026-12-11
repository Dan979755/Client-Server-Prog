package ru.university.equiprent.mapper;

import java.util.ArrayList;
import java.util.List;

import ru.university.equiprent.dto.ModeResponse;
import ru.university.equiprent.dto.SensorTargetDTO;
import ru.university.equiprent.model.Mode;
import ru.university.equiprent.model.SensorType;

public class ModeMapper {

    private ModeMapper() {
    }

    public static ModeResponse toResponse(Mode mode) {
        return new ModeResponse(
                mode.getId(),
                mode.getModeType(),
                mode.getMusicType(),
                mode.getTargetTemp(),
                mode.getTargetHumidity(),
                mode.getTargetCo2(),
                mode.getTargetLight());
    }

    // Целевое значение режима для конкретного типа датчика
    public static Double targetFor(Mode mode, SensorType type) {
        if (mode == null) {
            return null;
        }
        return switch (type) {
            case TEMP -> mode.getTargetTemp();
            case HUMIDITY -> mode.getTargetHumidity();
            case CO2 -> mode.getTargetCo2();
            case LIGHT -> mode.getTargetLight();
        };
    }

    public static List<SensorTargetDTO> targets(Mode mode) {
        List<SensorTargetDTO> targets = new ArrayList<>();
        if (mode == null) {
            return targets;
        }
        for (SensorType type : SensorType.values()) {
            targets.add(new SensorTargetDTO(type, targetFor(mode, type)));
        }
        return targets;
    }
}
