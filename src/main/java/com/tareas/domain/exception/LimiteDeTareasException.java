package com.tareas.domain.exception;

public class LimiteDeTareasException extends RuntimeException {
    public LimiteDeTareasException(int limite) {
        super("Se alcanzó el máximo de " + limite + " tareas. Elimina algunas para registrar nuevas.");
    }
}
