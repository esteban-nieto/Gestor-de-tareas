package com.tareas.domain.model;

import com.tareas.domain.exception.ValidationException;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public class Tarea {
    public static final int TITULO_MAXIMO = 200;

    private final String id;
    private final String titulo;
    private volatile boolean completada;
    private final Instant fechaCreacion;

    public Tarea(String titulo) {
        this(UUID.randomUUID().toString(), titulo, false, Instant.now());
    }

    public Tarea(String id, String titulo, boolean completada, Instant fechaCreacion) {
        if (id == null || id.isBlank()) {
            throw new ValidationException("La tarea necesita un id");
        }
        this.id = id;
        this.titulo = normalizarTitulo(titulo);
        this.completada = completada;
        this.fechaCreacion = Objects.requireNonNull(fechaCreacion, "fechaCreacion");
    }

    private static String normalizarTitulo(String titulo) {
        if (titulo == null || titulo.isBlank()) {
            throw new ValidationException("El titulo no puede estar vacio");
        }
        String limpio = titulo.strip();
        if (limpio.length() > TITULO_MAXIMO) {
            throw new ValidationException("El titulo no puede superar " + TITULO_MAXIMO + " caracteres");
        }
        if (limpio.chars().anyMatch(Character::isISOControl)) {
            throw new ValidationException("El titulo no puede tener saltos de linea ni caracteres de control");
        }
        return limpio;
    }

    public String getId() { return id; }
    public String getTitulo() { return titulo; }
    public boolean isCompletada() { return completada; }
    public void completar() { this.completada = true; }
    public Instant getFechaCreacion() { return fechaCreacion; }
}
