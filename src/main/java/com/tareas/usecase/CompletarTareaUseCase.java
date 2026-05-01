package com.tareas.usecase;

import org.springframework.stereotype.Component;
import com.tareas.application.port.out.Repository;
import com.tareas.domain.exception.ValidationException;
import com.tareas.domain.model.Tarea;

@Component
public class CompletarTareaUseCase {
    private final Repository repository;
    public CompletarTareaUseCase(Repository repository) { this.repository = repository; }
    public Tarea ejecutar(String id) {
        Tarea tarea = repository.buscarPorId(id)
            .orElseThrow(() -> new ValidationException("Tarea no encontrada"));
        tarea.completar();
        return repository.guardar(tarea);
    }
}