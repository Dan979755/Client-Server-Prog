package ru.university.equiprent.dto;

import ru.university.equiprent.model.ActuatorType;

/**
 * Состояние устройства салона.
 * detail — почему устройство включено/выключено (например, "23.5 °C выше цели 22.0 °C"),
 * manual — устройство сейчас под ручным управлением.
 */
public record ActuatorStateDto(
    ActuatorType actuator,
    boolean enabled,
    String detail,
    boolean manual
) {}
