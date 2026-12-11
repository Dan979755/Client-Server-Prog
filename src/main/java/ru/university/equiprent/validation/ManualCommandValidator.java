package ru.university.equiprent.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import ru.university.equiprent.dto.ManualControlRequest;
import ru.university.equiprent.model.ActuatorType;

public class ManualCommandValidator implements ConstraintValidator<ValidManualCommand, ManualControlRequest> {

    @Override
    public boolean isValid(ManualControlRequest request, ConstraintValidatorContext context) {
        if (request == null || request.musicType() == null) {
            return true;
        }
        return request.actuator() == ActuatorType.MUSIC && Boolean.TRUE.equals(request.enabled());
    }
}
