package ru.university.equiprent.exception;

import org.springframework.http.HttpStatus;

// Попытка создать то, что уже существует (режим, роль, право, логин)
public class DuplicateResourceException extends ApiException {

    public DuplicateResourceException(String message) {
        super(HttpStatus.CONFLICT, message);
    }
}
