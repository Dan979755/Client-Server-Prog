package ru.university.equiprent.validation;

// Общие поля целевых значений режима (реализуют ModeRequest и ModeSettingsRequest)
public interface ModeTargets {
    Double targetTemp();

    Double targetHumidity();

    Double targetCo2();

    Double targetLight();
}
