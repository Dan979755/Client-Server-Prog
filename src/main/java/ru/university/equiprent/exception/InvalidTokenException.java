package ru.university.equiprent.exception;

import org.springframework.http.HttpStatus;

// Refresh-токен недействителен, отозван или не найден в БД
public class InvalidTokenException extends ApiException {

    public InvalidTokenException(String message) {
        super(HttpStatus.UNAUTHORIZED, message);
    }
}
