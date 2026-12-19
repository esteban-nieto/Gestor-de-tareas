package com.tareas.usecase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.tareas.adapter.out.memory.InMemoryRepository;
import com.tareas.domain.exception.ValidationException;
import com.tareas.domain.model.Tarea;
import com.tareas.domain.service.TareaDomainService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CasosDeUsoTest {

    private InMemoryRepository repository;
    private CrearTareaUseCase crear;
    private CompletarTareaUseCase completar;

    @BeforeEach
    void setUp() {
        repository = new InMemoryRepository();
        crear = new CrearTareaUseCase(repository, new TareaDomainService());
        completar = new CompletarTareaUseCase(repository);
    }

    @Test
    void crearGuardaLaTarea() {
        Tarea tarea = crear.ejecutar("Leer capítulo 3");
        assertEquals(1, repository.listarTodos().size());
        assertEquals(tarea.getId(), repository.listarPendientes().get(0).getId());
    }

    @Test
    void completarMueveLaTareaACompletadas() {
        Tarea tarea = crear.ejecutar("Hacer taller");
        completar.ejecutar(tarea.getId());
        assertTrue(repository.listarPendientes().isEmpty());
        assertEquals(1, repository.listarCompletadas().size());
    }

    @Test
    void completarTareaInexistenteFalla() {
        assertThrows(ValidationException.class, () -> completar.ejecutar("no-existe"));
    }
}
