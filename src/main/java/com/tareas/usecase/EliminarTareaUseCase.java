package com.tareas.usecase;

import org.springframework.stereotype.Component;
import com.tareas.application.port.out.Repository;
import com.tareas.domain.exception.ValidationException;

@Component
public class EliminarTareaUseCase {
    private final Repository repository;
    public EliminarTareaUseCase(Repository repository) { this.repository = repository; }
    public boolean ejecutar(String id) {
        if (repository.buscarPorId(id).isEmpty()) {
            throw new ValidationException("Tarea no encontrada");
        }
        return repository.eliminar(id);
    }
}