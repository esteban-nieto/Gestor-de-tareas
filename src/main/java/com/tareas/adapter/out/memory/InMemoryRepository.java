package com.tareas.adapter.out.memory;

import com.tareas.application.port.out.Repository;
import com.tareas.domain.model.Tarea;
import org.springframework.stereotype.Component;
import org.springframework.context.annotation.Primary;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@Primary
public class InMemoryRepository implements Repository {
    private final Map<String, Tarea> store = new HashMap<>();

    @Override
    public Tarea guardar(Tarea tarea) {
        store.put(tarea.getId(), tarea);
        return tarea;
    }

    @Override
    public Optional<Tarea> buscarPorId(String id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<Tarea> listarTodos() {
        return store.values().stream().collect(Collectors.toList());
    }

    @Override
    public List<Tarea> listarPendientes() {
        return store.values().stream().filter(t -> !t.isCompletada()).collect(Collectors.toList());
    }

    @Override
    public List<Tarea> listarCompletadas() {
        return store.values().stream().filter(Tarea::isCompletada).collect(Collectors.toList());
    }

    @Override
    public boolean eliminar(String id) {
        return store.remove(id) != null;
    }
}