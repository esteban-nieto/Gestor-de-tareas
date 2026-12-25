package com.tareas.adapter.in.web;

import com.tareas.application.port.in.InputPort;
import com.tareas.domain.model.Tarea;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tareas")
public class TareaController {
    private final InputPort inputPort;

    public TareaController(InputPort inputPort) {
        this.inputPort = inputPort;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Tarea> crear(@RequestBody CrearTareaRequest body) {
        return ResponseEntity.status(HttpStatus.CREATED).body(inputPort.crearTarea(body.titulo()));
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
