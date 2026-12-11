package ru.university.equiprent.dto;

import java.time.LocalDateTime;
import java.util.List;

import ru.university.equiprent.model.SensorType;

// Данные для графика по датчику за период
public record SensorChartResponse(
    Long busId,
    SensorType type,
    String unit,
    LocalDateTime from,
    LocalDateTime to,
    int bucketMinutes,
    Double min,
    Double max,
    Double avg,
    Double target,
    List<ChartPointDto> points
) {}
