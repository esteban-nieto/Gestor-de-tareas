package com.tareas.application.service;

import com.tareas.application.port.in.InputPort;
import com.tareas.domain.model.Tarea;
import com.tareas.usecase.*;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TaskApplicationService implements InputPort {

    private final CrearTareaUseCase crearTareaUseCase;
    private final ListarTareasUseCase listarTareasUseCase;
    private final CompletarTareaUseCase completarTareaUseCase;
    private final ConsultarPendientesUseCase consultarPendientesUseCase;
    private final EliminarTareaUseCase eliminarTareaUseCase;

    public TaskApplicationService(
            CrearTareaUseCase crearTareaUseCase,
            ListarTareasUseCase listarTareasUseCase,
            CompletarTareaUseCase completarTareaUseCase,
            ConsultarPendientesUseCase consultarPendientesUseCase,
            EliminarTareaUseCase eliminarTareaUseCase) {
        this.crearTareaUseCase = crearTareaUseCase;
        this.listarTareasUseCase = listarTareasUseCase;
        this.completarTareaUseCase = completarTareaUseCase;
        this.consultarPendientesUseCase = consultarPendientesUseCase;
        this.eliminarTareaUseCase = eliminarTareaUseCase;
    }

    @Override
    public Tarea crearTarea(String titulo) {
        return crearTareaUseCase.ejecutar(titulo);
    }

    @Override
    public List<Tarea> listarTareas() {
        return listarTareasUseCase.ejecutar();
    }

    @Override
    public List<Tarea> listarPendientes() {
        return consultarPendientesUseCase.ejecutar();
    }

    @Override
    public Tarea completarTarea(String id) {
        return completarTareaUseCase.ejecutar(id);
    }

    @Override
    public boolean eliminarTarea(String id) {
        return eliminarTareaUseCase.ejecutar(id);
    }
}
