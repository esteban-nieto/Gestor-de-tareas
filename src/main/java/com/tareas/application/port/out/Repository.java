package com.tareas.application.port.out;

import com.tareas.domain.model.Tarea;

import java.util.List;
import java.util.Optional;

public interface Repository {
    Tarea guardar(Tarea tarea);
    Optional<Tarea> actualizar(Tarea tarea);
    Optional<Tarea> buscarPorId(String id);
    List<Tarea> listarTodos();
    List<Tarea> listarPendientes();
    List<Tarea> listarCompletadas();
    long contar();
    boolean eliminar(String id);
}
