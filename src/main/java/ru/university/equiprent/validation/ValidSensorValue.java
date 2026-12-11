package ru.university.equiprent.validation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

/**
 * Проверяет, что значение датчика попадает в допустимый диапазон для его типа
 * (например, влажность 0..100 %, CO2 0..5000 ppm). Ставится на SensorDataRequest.
 */
@Documented
@Constraint(validatedBy = SensorValueValidator.class)
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidSensorValue {
    String message() default "Значение вне допустимого диапазона для этого типа датчика";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
