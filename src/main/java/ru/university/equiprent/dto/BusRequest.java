package ru.university.equiprent.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import ru.university.equiprent.model.ModeType;

public record BusRequest(
    @NotBlank(message = "Модель автобуса обязательна")
    @Size(max = 100, message = "Модель — не длиннее 100 символов")
    String model,

    @Size(max = 200, message = "Маршрут — не длиннее 200 символов")
    String location,

    // Если не указан — AUTO
    ModeType modeType
) {}
