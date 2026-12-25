package com.tareas.adapter.out.memory;

import com.tareas.application.port.out.Repository;
import com.tareas.domain.model.Tarea;
import org.springframework.stereotype.Component;
import org.springframework.context.annotation.Primary;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;

@Component
@Primary
public class InMemoryRepository implements Repository {
    private static final Comparator<Tarea> POR_FECHA =
        Comparator.comparing(Tarea::getFechaCreacion).thenComparing(Tarea::getId);

    private final Map<String, Tarea> store = new ConcurrentHashMap<>();

    @Override
    public Tarea guardar(Tarea tarea) {
        store.put(tarea.getId(), tarea);
        return tarea;
    }

    // replace solo escribe si la clave sigue existiendo, así no revive una tarea borrada en paralelo
    @Override
    public Optional<Tarea> actualizar(Tarea tarea) {
        return store.replace(tarea.getId(), tarea) == null ? Optional.empty() : Optional.of(tarea);
    }

    @Override
    public Optional<Tarea> buscarPorId(String id) {
        return id == null ? Optional.empty() : Optional.ofNullable(store.get(id));
    }

    @Override
    public List<Tarea> listarTodos() {
        return listar(t -> true);
    }

    @Override
    public List<Tarea> listarPendientes() {
        return listar(t -> !t.isCompletada());
    }

    @Override
    public List<Tarea> listarCompletadas() {
        return listar(Tarea::isCompletada);
    }

    @Override
    public long contar() {
        return store.size();
    }

    @Override
    public boolean eliminar(String id) {
        return id != null && store.remove(id) != null;
    }

    private List<Tarea> listar(Predicate<Tarea> filtro) {
        return store.values().stream().filter(filtro).sorted(POR_FECHA).toList();
    }
}
