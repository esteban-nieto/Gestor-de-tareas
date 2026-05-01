package com.tareas.domain.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class Tarea {
    private final String id;
    private String titulo;
    private boolean completada;
    private final LocalDateTime fechaCreacion;

    public Tarea(String titulo) {
        if (titulo == null || titulo.trim().isEmpty()) {
            throw new IllegalArgumentException("El titulo no puede estar vacio");
        }
        this.id = java.util.UUID.randomUUID().toString();
        this.titulo = titulo;
        this.completada = false;
        this.fechaCreacion = LocalDateTime.now();
    }

    public Tarea(String id, String titulo, boolean completada, LocalDateTime fechaCreacion) {
        this.id = id;
        this.titulo = titulo;
        this.completada = completada;
        this.fechaCreacion = fechaCreacion;
    }

    public String getId() { return id; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public boolean isCompletada() { return completada; }
    public void completar() { this.completada = true; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
}