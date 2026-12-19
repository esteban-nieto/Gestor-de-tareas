package com.tareas.adapter;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.tareas.adapter.out.memory.InMemoryRepository;
import com.tareas.domain.model.Tarea;
import org.junit.jupiter.api.Test;

class InMemoryRepositoryTest {

    @Test
    void eliminarQuitaLaTarea() {
        InMemoryRepository repository = new InMemoryRepository();
        Tarea tarea = repository.guardar(new Tarea("Revisar correo"));
        assertTrue(repository.eliminar(tarea.getId()));
        assertFalse(repository.buscarPorId(tarea.getId()).isPresent());
        assertFalse(repository.eliminar(tarea.getId()));
    }
}
