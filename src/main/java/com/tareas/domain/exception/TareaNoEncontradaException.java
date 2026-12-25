package com.tareas.domain.exception;

public class TareaNoEncontradaException extends RuntimeException {
    public TareaNoEncontradaException() {
        super("Tarea no encontrada");
    }
}
