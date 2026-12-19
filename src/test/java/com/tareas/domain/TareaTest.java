package com.tareas.domain;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.tareas.domain.exception.ValidationException;
import com.tareas.domain.model.Tarea;
import com.tareas.domain.service.TareaDomainService;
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
    void completarMarcaLaTarea() {
        Tarea tarea = new Tarea("Entregar informe");
        tarea.completar();
        assertTrue(tarea.isCompletada());
    }

    @Test
    void tituloVacioNoSePermite() {
        assertThrows(IllegalArgumentException.class, () -> new Tarea("   "));
        assertThrows(IllegalArgumentException.class, () -> new Tarea(null));
    }

    @Test
    void servicioDeDominioRechazaTareaNula() {
        assertThrows(ValidationException.class, () -> domainService.validarTarea(null));
    }
}
