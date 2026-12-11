package ru.university.equiprent.dto;

import jakarta.validation.constraints.NotNull;
import ru.university.equiprent.model.ActuatorType;
import ru.university.equiprent.model.MusicType;
import ru.university.equiprent.validation.ValidManualCommand;

// Ручная команда: включить/выключить устройство; для MUSIC можно выбрать жанр
@ValidManualCommand
public record ManualControlRequest(
    @NotNull(message = "Устройство обязательно")
    ActuatorType actuator,

    @NotNull(message = "Укажите enabled: true или false")
    Boolean enabled,

    MusicType musicType
) {}
