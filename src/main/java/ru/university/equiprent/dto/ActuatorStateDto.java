package ru.university.equiprent.dto;

import ru.university.equiprent.model.ActuatorType;

/**
 * Состояние устройства салона.
 * detail — почему устройство включено/выключено (например, "23.5 °C > 22.0 °C").
 */
public record ActuatorStateDto(
    ActuatorType actuator,
    boolean enabled,
    String detail
) {}
