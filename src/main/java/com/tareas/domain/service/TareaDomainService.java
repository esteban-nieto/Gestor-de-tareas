package com.tareas.domain.service;

import org.springframework.stereotype.Component;
import com.tareas.domain.exception.ValidationException;
import com.tareas.domain.model.Tarea;

@Component
public class TareaDomainService {
    public void validarTarea(Tarea tarea) {
        if (tarea == null) {
            throw new ValidationException("La tarea no puede ser null");
        }
        if (tarea.getTitulo() == null || tarea.getTitulo().isBlank()) {
            throw new ValidationException("El titulo no puede estar vacio");
        }
        if (tarea.getTitulo().length() > Tarea.TITULO_MAXIMO) {
            throw new ValidationException("El titulo no puede superar " + Tarea.TITULO_MAXIMO + " caracteres");
        }
    }
}
