package ru.university.equiprent.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class ModeTargetsValidator implements ConstraintValidator<ValidModeTargets, ModeTargets> {

    @Override
    public boolean isValid(ModeTargets targets, ConstraintValidatorContext context) {
        if (targets == null) {
            return true;
        }
        context.disableDefaultConstraintViolation();
        boolean valid = true;
        valid &= check(context, "targetTemp", targets.targetTemp(), 16, 28, "°C");
        valid &= check(context, "targetHumidity", targets.targetHumidity(), 30, 70, "%");
        valid &= check(context, "targetCo2", targets.targetCo2(), 400, 1200, "ppm");
        valid &= check(context, "targetLight", targets.targetLight(), 50, 1000, "лк");
        return valid;
    }

    private boolean check(ConstraintValidatorContext context, String field, Double value,
            double min, double max, String unit) {
        if (value == null || (value >= min && value <= max)) {
            return true;
        }
        context.buildConstraintViolationWithTemplate(
                String.format("должно быть от %.0f до %.0f %s", min, max, unit))
                .addPropertyNode(field)
                .addConstraintViolation();
        return false;
    }
}
