package com.tareas.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.tareas.domain.exception.ValidationException;
import com.tareas.domain.model.Tarea;
import com.tareas.domain.service.TareaDomainService;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class TareaTest {

    private final TareaDomainService domainService = new TareaDomainService();

    @Test
    void nuevaTareaEmpiezaPendienteYConId() {
        Tarea tarea = new Tarea("Estudiar para el parcial");
        assertNotNull(tarea.getId());
        assertNotNull(tarea.getFechaCreacion());
        assertFalse(tarea.isCompletada());
    }

    @Test
    void cadaTareaTieneSuPropioId() {
        assertNotEquals(new Tarea("Una").getId(), new Tarea("Otra").getId());
    }

    @Test
    void completarMarcaLaTarea() {
        Tarea tarea = new Tarea("Entregar informe");
        tarea.completar();
        assertTrue(tarea.isCompletada());
    }

    @Test
    void completarDosVecesNoCambiaNada() {
        Tarea tarea = new Tarea("Entregar informe");
        tarea.completar();
        tarea.completar();
        assertTrue(tarea.isCompletada());
    }

    @Test
    void tituloVacioNoSePermite() {
        assertThrows(ValidationException.class, () -> new Tarea("   "));
        assertThrows(ValidationException.class, () -> new Tarea(null));
        assertThrows(ValidationException.class, () -> new Tarea("\u2003\t"));
    }

    @Test
    void elTituloSeGuardaSinEspaciosAlrededor() {
        assertEquals("Leer capítulo 3", new Tarea("  Leer capítulo 3 \n").getTitulo());
    }

    @Test
    void tituloConElMaximoDeCaracteresSePermite() {
        String titulo = "a".repeat(Tarea.TITULO_MAXIMO);
        assertEquals(titulo, new Tarea(titulo).getTitulo());
    }

    @Test
    void tituloMasLargoQueElMaximoSeRechaza() {
        String titulo = "a".repeat(Tarea.TITULO_MAXIMO + 1);
        assertThrows(ValidationException.class, () -> new Tarea(titulo));
    }

    @Test
    void tituloConCaracteresDeControlSeRechaza() {
        assertThrows(ValidationException.class, () -> new Tarea("Linea uno\nLinea dos"));
        assertThrows(ValidationException.class, () -> new Tarea("Taller\u0000"));
    }

    @Test
    void reconstruirSinIdOSinFechaFalla() {
        Instant ahora = Instant.now();
        assertThrows(ValidationException.class, () -> new Tarea(null, "Taller", false, ahora));
        assertThrows(ValidationException.class, () -> new Tarea(" ", "Taller", false, ahora));
        assertThrows(NullPointerException.class, () -> new Tarea("id-1", "Taller", false, null));
    }

    @Test
    void servicioDeDominioRechazaTareaNula() {
        assertThrows(ValidationException.class, () -> domainService.validarTarea(null));
    }
}
