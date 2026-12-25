package com.tareas.usecase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.tareas.adapter.out.memory.InMemoryRepository;
import com.tareas.domain.exception.LimiteDeTareasException;
import com.tareas.domain.exception.TareaNoEncontradaException;
import com.tareas.domain.exception.ValidationException;
import com.tareas.domain.model.Tarea;
import com.tareas.domain.service.TareaDomainService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CasosDeUsoTest {

    private InMemoryRepository repository;
    private CrearTareaUseCase crear;
    private CompletarTareaUseCase completar;
    private EliminarTareaUseCase eliminar;

    @BeforeEach
    void setUp() {
        repository = new InMemoryRepository();
        crear = new CrearTareaUseCase(repository, new TareaDomainService());
        completar = new CompletarTareaUseCase(repository);
        eliminar = new EliminarTareaUseCase(repository);
    }

    @Test
    void crearGuardaLaTarea() {
        Tarea tarea = crear.ejecutar("Leer capítulo 3");
        assertEquals(1, repository.listarTodos().size());
        assertEquals(tarea.getId(), repository.listarPendientes().get(0).getId());
    }

    @Test
    void crearConTituloVacioNoGuardaNada() {
        assertThrows(ValidationException.class, () -> crear.ejecutar("  "));
        assertEquals(0, repository.contar());
    }

    @Test
    void crearRespetaElMaximoDeTareas() {
        for (int i = 0; i < CrearTareaUseCase.MAXIMO_TAREAS; i++) {
            crear.ejecutar("Tarea " + i);
        }
        assertThrows(LimiteDeTareasException.class, () -> crear.ejecutar("Una más"));
        assertEquals(CrearTareaUseCase.MAXIMO_TAREAS, repository.contar());
    }

    @Test
    void completarMueveLaTareaACompletadas() {
        Tarea tarea = crear.ejecutar("Hacer taller");
        completar.ejecutar(tarea.getId());
        assertTrue(repository.listarPendientes().isEmpty());
        assertEquals(1, repository.listarCompletadas().size());
    }

    @Test
    void completarUnaTareaYaCompletadaEsIdempotente() {
        Tarea tarea = crear.ejecutar("Hacer taller");
        completar.ejecutar(tarea.getId());
        Tarea otraVez = completar.ejecutar(tarea.getId());
        assertTrue(otraVez.isCompletada());
        assertEquals(1, repository.contar());
    }

    @Test
    void completarTareaInexistenteFalla() {
        assertThrows(TareaNoEncontradaException.class, () -> completar.ejecutar("no-existe"));
    }

    @Test
    void completarUnaTareaEliminadaFallaYNoLaRevive() {
        Tarea tarea = crear.ejecutar("Hacer taller");
        eliminar.ejecutar(tarea.getId());
        assertThrows(TareaNoEncontradaException.class, () -> completar.ejecutar(tarea.getId()));
        assertEquals(0, repository.contar());
    }

    @Test
    void eliminarQuitaLaTarea() {
        Tarea tarea = crear.ejecutar("Hacer taller");
        eliminar.ejecutar(tarea.getId());
        assertEquals(0, repository.contar());
    }

    @Test
    void eliminarDosVecesFallaLaSegunda() {
        Tarea tarea = crear.ejecutar("Hacer taller");
        eliminar.ejecutar(tarea.getId());
        assertThrows(TareaNoEncontradaException.class, () -> eliminar.ejecutar(tarea.getId()));
    }

    @Test
    void eliminarTareaInexistenteFalla() {
        assertThrows(TareaNoEncontradaException.class, () -> eliminar.ejecutar("no-existe"));
        assertThrows(TareaNoEncontradaException.class, () -> eliminar.ejecutar(null));
    }
}
