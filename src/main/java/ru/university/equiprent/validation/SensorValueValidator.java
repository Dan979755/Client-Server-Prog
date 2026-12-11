package ru.university.equiprent.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import ru.university.equiprent.dto.SensorDataRequest;

public class SensorValueValidator implements ConstraintValidator<ValidSensorValue, SensorDataRequest> {

    @Override
    public boolean isValid(SensorDataRequest request, ConstraintValidatorContext context) {
        if (request == null || request.sensorType() == null || request.value() == null) {
            // пустые поля проверяет @NotNull
            return true;
        }
        if (SensorRanges.isValid(request.sensorType(), request.value())) {
            return true;
        }
        // понятное сообщение с диапазоном для конкретного типа
        context.disableDefaultConstraintViolation();
        context.buildConstraintViolationWithTemplate(
                "Значение " + request.value() + " недопустимо. Диапазон " + SensorRanges.describe(request.sensorType()))
                .addPropertyNode("value")
                .addConstraintViolation();
        return false;
    }
}
