package ru.university.equiprent.validation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

/**
 * Проверяет ручную команду: жанр музыки можно указать только для MUSIC
 * и только при включении; кондиционер и обогрев нельзя включить одновременно — это проверяет сервис.
 */
@Documented
@Constraint(validatedBy = ManualCommandValidator.class)
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidManualCommand {
    String message() default "musicType указывается только для MUSIC при enabled=true";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
