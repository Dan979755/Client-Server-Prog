package ru.university.equiprent.model;

// Исполнительные устройства салона, которыми управляет система
public enum ActuatorType {
    AIR_CONDITIONER, // кондиционер (охлаждение)
    HEATER,          // обогрев
    VENTILATION,     // вентиляция (снижает CO2)
    HUMIDIFIER,      // увлажнитель
    LIGHT,           // освещение салона
    MUSIC            // музыка
}
