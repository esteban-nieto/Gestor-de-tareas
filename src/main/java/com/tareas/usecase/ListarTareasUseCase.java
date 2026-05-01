package com.tareas.usecase;

import org.springframework.stereotype.Component;
import com.tareas.application.port.out.Repository;
import com.tareas.domain.model.Tarea;
import java.util.List;

@Component
public class ListarTareasUseCase {
    private final Repository repository;
    public ListarTareasUseCase(Repository repository) { this.repository = repository; }
    public List<Tarea> ejecutar() { return repository.listarTodos(); }
}