package ru.university.equiprent.exception;

import java.time.LocalDateTime;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MultipartException;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestControllerAdvice
public class ApiExceptionHandler {

    // Все собственные исключения проекта (404, 409, 400)
    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ErrorDetails> appExceptionHandler(ApiException e, WebRequest request) {
        log.warn("Ошибка {}: {} ({})", e.getStatus().value(), e.getMessage(), request.getDescription(false));
        return build(e.getStatus(), e.getMessage(), request);
    }

    // Ошибки @Valid: полей (@NotNull...) и уровня класса (@ValidSensorValue, @ValidModeTargets)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorDetails> validationExceptionHandler(MethodArgumentNotValidException e, WebRequest request) {
        String fieldErrors = e.getBindingResult().getFieldErrors().stream()
                .map(fieldError -> fieldError.getField() + ": " + fieldError.getDefaultMessage())
                .collect(Collectors.joining("; "));
        String globalErrors = e.getBindingResult().getGlobalErrors().stream()
                .map(error -> error.getDefaultMessage())
                .collect(Collectors.joining("; "));
        String message = Stream.of(fieldErrors, globalErrors)
                .filter(text -> !text.isBlank())
                .collect(Collectors.joining("; "));
        log.warn("Ошибка валидации: {} ({})", message, request.getDescription(false));
        return build(HttpStatus.BAD_REQUEST, message, request);
    }

    // Некорректный JSON или неизвестное значение enum (например, sensorType: "PRESSURE")
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorDetails> notReadableExceptionHandler(HttpMessageNotReadableException e, WebRequest request) {
        log.warn("Некорректное тело запроса: {}", e.getMostSpecificCause().getMessage());
        return build(HttpStatus.BAD_REQUEST,
                "Некорректное тело запроса. Проверьте JSON и значения перечислений", request);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorDetails> typeMismatchExceptionHandler(MethodArgumentTypeMismatchException e, WebRequest request) {
        String message = "Неверное значение параметра '" + e.getName() + "': " + e.getValue();
        log.warn(message);
        return build(HttpStatus.BAD_REQUEST, message, request);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorDetails> missingParameterExceptionHandler(MissingServletRequestParameterException e, WebRequest request) {
        String message = "Не передан обязательный параметр '" + e.getParameterName() + "'";
        log.warn(message);
        return build(HttpStatus.BAD_REQUEST, message, request);
    }

    @ExceptionHandler(MultipartException.class)
    public ResponseEntity<ErrorDetails> multipartExceptionHandler(MultipartException e, WebRequest request) {
        log.warn("Ошибка загрузки файла: {}", e.getMessage());
        return build(HttpStatus.BAD_REQUEST, "Ожидается файл в поле 'file'", request);
    }

    // Неверный логин или пароль
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorDetails> authenticationExceptionHandler(AuthenticationException e, WebRequest request) {
        log.warn("Ошибка аутентификации: {}", e.getMessage());
        return build(HttpStatus.UNAUTHORIZED, "Неверный логин или пароль", request);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorDetails> accessDeniedExceptionHandler(AccessDeniedException e, WebRequest request) {
        log.warn("Доступ запрещён: {}", request.getDescription(false));
        return build(HttpStatus.FORBIDDEN, "Недостаточно прав для этого действия", request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorDetails> globalExceptionHandler(Exception e, WebRequest request) {
        log.error("Необработанная ошибка: {}", e.getMessage(), e);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage(), request);
    }

    private ResponseEntity<ErrorDetails> build(HttpStatus status, String message, WebRequest request) {
        ErrorDetails error = new ErrorDetails(
                LocalDateTime.now(),
                status.value(),
                status.getReasonPhrase(),
                message,
                request.getDescription(false));
        return new ResponseEntity<>(error, status);
    }
}
