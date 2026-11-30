package com.relacionamento.exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

/**
 * Transforma as exceções em respostas JSON com o status code correto.
 */
@ControllerAdvice
public class ResourceExceptionHandler {

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<StandardError> apiException(ApiException e) {
        StandardError err = new StandardError(e.getStatus().value(), e.getMessage());
        return ResponseEntity.status(e.getStatus()).body(err);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<StandardError> invalidBody(HttpMessageNotReadableException e) {
        StandardError err = new StandardError(400, "Corpo da requisição inválido (datas no formato yyyy-MM-dd).");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(err);
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<StandardError> fileTooBig(MaxUploadSizeExceededException e) {
        StandardError err = new StandardError(400, "Arquivo muito grande (máximo 5MB).");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(err);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<StandardError> duplicated(DataIntegrityViolationException e) {
        StandardError err = new StandardError(409, "Registro duplicado ou inválido.");
        return ResponseEntity.status(HttpStatus.CONFLICT).body(err);
    }
}
