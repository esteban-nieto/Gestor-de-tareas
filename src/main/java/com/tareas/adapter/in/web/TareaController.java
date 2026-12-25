package com.tareas.adapter.in.web;

import com.tareas.application.port.in.InputPort;
import com.tareas.domain.model.Tarea;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tareas")
public class TareaController {
    private final InputPort inputPort;

    public TareaController(InputPort inputPort) {
        this.inputPort = inputPort;
    }

    @PostMapping
    public Tarea crear(@RequestBody Map<String, String> body) {
        return inputPort.crearTarea(body.get("titulo"));
    }

    @GetMapping
    public List<Tarea> listar() {
        return inputPort.listarTareas();
    }

    @GetMapping("/pendientes")
    public List<Tarea> pendientes() {
        return inputPort.listarPendientes();
    }

    @PatchMapping("/{id}/completar")
    public Tarea completar(@PathVariable String id) {
        return inputPort.completarTarea(id);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable String id) {
        inputPort.eliminarTarea(id);
        return ResponseEntity.noContent().build();
    }
}