package com.example.mongodb.ipr.exception;

/**
 * Используется при неудачной попытке обновления данных о пациенте
 * для передачи правильного HttpStatus в качестве ответа на запрос.
 *
 * @author Никита Борисов
 */
public class PatientUpdateException extends RuntimeException {

    public PatientUpdateException(String message) {
        super(message);
    }

}
