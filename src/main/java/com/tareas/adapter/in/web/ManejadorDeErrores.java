package com.tareas.adapter.in.web;

import com.tareas.domain.exception.LimiteDeTareasException;
import com.tareas.domain.exception.TareaNoEncontradaException;
import com.tareas.domain.exception.ValidationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(assignableTypes = TareaController.class)
public class ManejadorDeErrores {

    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<ProblemDetail> validacion(ValidationException e) {
        return responder(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    @ExceptionHandler(TareaNoEncontradaException.class)
    public ResponseEntity<ProblemDetail> noEncontrada(TareaNoEncontradaException e) {
        return responder(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(LimiteDeTareasException.class)
    public ResponseEntity<ProblemDetail> limite(LimiteDeTareasException e) {
        return responder(HttpStatus.CONFLICT, e.getMessage());
    }

    private ResponseEntity<ProblemDetail> responder(HttpStatus estado, String mensaje) {
        return ResponseEntity.status(estado).body(ProblemDetail.forStatusAndDetail(estado, mensaje));
    }
}
