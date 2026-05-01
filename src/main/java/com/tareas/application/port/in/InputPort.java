package com.tareas.application.port.in;

import com.tareas.domain.model.Tarea;

import java.util.List;

public interface InputPort {
    Tarea crearTarea(String titulo);
    List<Tarea> listarTareas();
    List<Tarea> listarPendientes();
    Tarea completarTarea(String id);
    boolean eliminarTarea(String id);
}