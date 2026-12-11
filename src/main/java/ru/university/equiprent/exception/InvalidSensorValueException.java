package ru.university.equiprent.exception;

import org.springframework.http.HttpStatus;

import ru.university.equiprent.model.SensorType;
import ru.university.equiprent.validation.SensorRanges;

// Значение датчика вне физически допустимого диапазона
public class InvalidSensorValueException extends ApiException {

    public InvalidSensorValueException(SensorType type, Double value) {
        super(HttpStatus.BAD_REQUEST, "Значение " + value + " недопустимо. Диапазон " + SensorRanges.describe(type));
    }
}
