package ru.university.equiprent.validation;

import ru.university.equiprent.model.SensorType;

/**
 * Физически допустимые диапазоны показаний датчиков.
 * Значение вне диапазона считается неисправностью датчика и не сохраняется.
 */
public final class SensorRanges {

    private SensorRanges() {
    }

    public static double min(SensorType type) {
        return switch (type) {
            case TEMP -> -40.0;
            case CO2 -> 0.0;
            case HUMIDITY -> 0.0;
            case LIGHT -> 0.0;
        };
    }

    public static double max(SensorType type) {
        return switch (type) {
            case TEMP -> 60.0;
            case CO2 -> 5000.0;
            case HUMIDITY -> 100.0;
            case LIGHT -> 100000.0;
        };
    }

    public static boolean isValid(SensorType type, Double value) {
        return value != null && !value.isNaN() && value >= min(type) && value <= max(type);
    }

    public static String describe(SensorType type) {
        return String.format("%s: от %.0f до %.0f", type, min(type), max(type));
    }
}
