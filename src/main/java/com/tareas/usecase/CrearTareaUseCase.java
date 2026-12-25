package com.tareas.usecase;

import org.springframework.stereotype.Component;
import com.tareas.application.port.out.Repository;
import com.tareas.domain.exception.LimiteDeTareasException;
import com.tareas.domain.model.Tarea;
import com.tareas.domain.service.TareaDomainService;

@Component
public class CrearTareaUseCase {
    // Todo vive en memoria; sin tope cualquiera podría llenar el heap con POSTs
    public static final int MAXIMO_TAREAS = 500;

    private final Repository repository;
    private final TareaDomainService domainService;
    public CrearTareaUseCase(Repository repository, TareaDomainService domainService) {
        this.repository = repository;
        this.domainService = domainService;
    }
    public Tarea ejecutar(String titulo) {
        Tarea tarea = new Tarea(titulo);
        domainService.validarTarea(tarea);
        if (repository.contar() >= MAXIMO_TAREAS) {
            throw new LimiteDeTareasException(MAXIMO_TAREAS);
        }
        return repository.guardar(tarea);
    }
}
