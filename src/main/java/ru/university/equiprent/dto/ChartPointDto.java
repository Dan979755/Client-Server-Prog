package ru.university.equiprent.dto;

import java.time.LocalDateTime;

// Точка графика: начало интервала и среднее значение за интервал
public record ChartPointDto(LocalDateTime timestamp, Double value) {}
