package ru.university.equiprent.exception;

import org.springframework.http.HttpStatus;

import ru.university.equiprent.model.ModeType;

// Нельзя удалить режим, пока его используют автобусы
public class ModeInUseException extends ApiException {

    public ModeInUseException(ModeType modeType, long busCount) {
        super(HttpStatus.CONFLICT, "Режим " + modeType + " используется в " + busCount
                + " автобусах. Сначала переключите их на другой режим");
    }
}
