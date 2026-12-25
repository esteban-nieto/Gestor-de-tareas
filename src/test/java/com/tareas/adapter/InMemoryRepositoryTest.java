package com.tareas.adapter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.tareas.adapter.out.memory.InMemoryRepository;
import com.tareas.domain.model.Tarea;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;

class InMemoryRepositoryTest {

    private final InMemoryRepository repository = new InMemoryRepository();

    @Test
    void eliminarQuitaLaTarea() {
        Tarea tarea = repository.guardar(new Tarea("Revisar correo"));
        assertTrue(repository.eliminar(tarea.getId()));
        assertFalse(repository.buscarPorId(tarea.getId()).isPresent());
        assertFalse(repository.eliminar(tarea.getId()));
    }

    @Test
    void idNuloNoRevientaElRepositorio() {
        assertFalse(repository.buscarPorId(null).isPresent());
        assertFalse(repository.eliminar(null));
    }

    @Test
    void actualizarNoReviveUnaTareaEliminada() {
        Tarea tarea = repository.guardar(new Tarea("Parcial de física"));
        repository.eliminar(tarea.getId());

        tarea.completar();
        assertTrue(repository.actualizar(tarea).isEmpty());
        assertEquals(0, repository.contar());
    }

    @Test
    void actualizarGuardaElCambioDeUnaTareaExistente() {
        Tarea tarea = repository.guardar(new Tarea("Parcial de física"));
        tarea.completar();
        assertTrue(repository.actualizar(tarea).isPresent());
        assertEquals(1, repository.listarCompletadas().size());
    }

    @Test
    void listarDevuelveLasTareasEnOrdenDeCreacion() {
        Instant base = Instant.parse("2026-12-01T10:00:00Z");
        repository.guardar(new Tarea("c", "Tercera", false, base.plusSeconds(20)));
        repository.guardar(new Tarea("a", "Primera", false, base));
        repository.guardar(new Tarea("b", "Segunda", true, base.plusSeconds(10)));

        List<String> ids = repository.listarTodos().stream().map(Tarea::getId).toList();
        assertEquals(List.of("a", "b", "c"), ids);
        assertEquals(List.of("a", "c"), repository.listarPendientes().stream().map(Tarea::getId).toList());
    }

    @Test
    void guardarDesdeVariosHilosNoPierdeTareas() throws Exception {
        int hilos = 8;
        int porHilo = 500;
        ExecutorService pool = Executors.newFixedThreadPool(hilos);
        CountDownLatch salida = new CountDownLatch(1);
        List<Future<?>> trabajos = new ArrayList<>();
        try {
            for (int h = 0; h < hilos; h++) {
                trabajos.add(pool.submit(() -> {
                    salida.await();
                    for (int i = 0; i < porHilo; i++) {
                        repository.guardar(new Tarea("Tarea " + i));
                        repository.listarPendientes();
                    }
                    return null;
                }));
            }
            salida.countDown();
            for (Future<?> trabajo : trabajos) {
                trabajo.get(30, TimeUnit.SECONDS);
            }
        } finally {
            pool.shutdownNow();
        }
        assertEquals(hilos * porHilo, repository.contar());
        assertEquals(hilos * porHilo, repository.listarTodos().size());
    }
}
