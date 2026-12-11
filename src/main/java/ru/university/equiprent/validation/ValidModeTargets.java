package ru.university.equiprent.validation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

/**
 * Проверяет, что целевые значения режима комфортны и безопасны для пассажиров:
 * температура 16..28 °C, влажность 30..70 %, CO2 400..1200 ppm, освещённость 50..1000 лк.
 * Пустые (null) значения не проверяются.
 */
@Documented
@Constraint(validatedBy = ModeTargetsValidator.class)
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidModeTargets {
    String message() default "Целевые значения режима вне допустимых границ";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
