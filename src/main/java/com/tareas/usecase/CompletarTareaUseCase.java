package com.tareas.usecase;

import org.springframework.stereotype.Component;
import com.tareas.application.port.out.Repository;
import com.tareas.domain.exception.TareaNoEncontradaException;
import com.tareas.domain.model.Tarea;

@Component
public class CompletarTareaUseCase {
    private final Repository repository;
    public CompletarTareaUseCase(Repository repository) { this.repository = repository; }
    public Tarea ejecutar(String id) {
        Tarea tarea = repository.buscarPorId(id).orElseThrow(TareaNoEncontradaException::new);
        tarea.completar();
        return repository.actualizar(tarea).orElseThrow(TareaNoEncontradaException::new);
    }
}
