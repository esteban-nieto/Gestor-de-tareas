package com.tareas.usecase;

import org.springframework.stereotype.Component;
import com.tareas.application.port.out.Repository;
import com.tareas.domain.model.Tarea;
import com.tareas.domain.service.TareaDomainService;

@Component
public class CrearTareaUseCase {
    private final Repository repository;
    private final TareaDomainService domainService;
    public CrearTareaUseCase(Repository repository, TareaDomainService domainService) {
        this.repository = repository;
        this.domainService = domainService;
    }
    public Tarea ejecutar(String titulo) {
        Tarea tarea = new Tarea(titulo);
        domainService.validarTarea(tarea);
        return repository.guardar(tarea);
    }
}