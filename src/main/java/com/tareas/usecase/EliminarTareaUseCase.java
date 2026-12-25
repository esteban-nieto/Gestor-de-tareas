package com.tareas.usecase;

import org.springframework.stereotype.Component;
import com.tareas.application.port.out.Repository;
import com.tareas.domain.exception.TareaNoEncontradaException;

@Component
public class EliminarTareaUseCase {
    private final Repository repository;
    public EliminarTareaUseCase(Repository repository) { this.repository = repository; }
    public void ejecutar(String id) {
        if (!repository.eliminar(id)) {
            throw new TareaNoEncontradaException();
        }
    }
}
