package com.tareas.adapter.in.web;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.tareas.application.port.in.InputPort;
import com.tareas.domain.exception.LimiteDeTareasException;
import com.tareas.domain.exception.TareaNoEncontradaException;
import com.tareas.domain.exception.ValidationException;
import com.tareas.domain.model.Tarea;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(TareaController.class)
class TareaControllerTest {

    private static final Instant CREADA = Instant.parse("2026-12-25T15:00:00Z");

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private InputPort inputPort;

    @Test
    void crearResponde201ConLaTarea() throws Exception {
        when(inputPort.crearTarea("Taller")).thenReturn(new Tarea("t-1", "Taller", false, CREADA));

        mvc.perform(post("/api/tareas").contentType(MediaType.APPLICATION_JSON).content("{\"titulo\":\"Taller\"}"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").value("t-1"))
            .andExpect(jsonPath("$.titulo").value("Taller"))
            .andExpect(jsonPath("$.completada").value(false))
            .andExpect(jsonPath("$.fechaCreacion").value("2026-12-25T15:00:00Z"));
    }

    @Test
    void tituloInvalidoResponde400SinTraza() throws Exception {
        when(inputPort.crearTarea(any())).thenThrow(new ValidationException("El titulo no puede estar vacio"));

        mvc.perform(post("/api/tareas").contentType(MediaType.APPLICATION_JSON).content("{\"titulo\":\"  \"}"))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.detail").value("El titulo no puede estar vacio"))
            .andExpect(jsonPath("$.trace").doesNotExist());
    }

    @Test
    void crearSinJsonResponde415() throws Exception {
        mvc.perform(post("/api/tareas").contentType(MediaType.TEXT_PLAIN).content("titulo=Taller"))
            .andExpect(status().isUnsupportedMediaType());
        verifyNoInteractions(inputPort);
    }

    @Test
    void jsonMalFormadoResponde400() throws Exception {
        mvc.perform(post("/api/tareas").contentType(MediaType.APPLICATION_JSON).content("{\"titulo\":"))
            .andExpect(status().isBadRequest());
        verifyNoInteractions(inputPort);
    }

    @Test
    void cuerpoDemasiadoGrandeResponde413() throws Exception {
        String enorme = "{\"titulo\":\"" + "a".repeat((int) LimiteCuerpoFilter.MAXIMO_BYTES) + "\"}";

        mvc.perform(post("/api/tareas").contentType(MediaType.APPLICATION_JSON).content(enorme))
            .andExpect(status().isPayloadTooLarge());
        verifyNoInteractions(inputPort);
    }

    @Test
    void cuerpoSinLongitudResponde411() throws Exception {
        mvc.perform(post("/api/tareas").contentType(MediaType.APPLICATION_JSON).header("Transfer-Encoding", "chunked"))
            .andExpect(status().isLengthRequired());
        verifyNoInteractions(inputPort);
    }

    @Test
    void limiteDeTareasResponde409() throws Exception {
        when(inputPort.crearTarea(any())).thenThrow(new LimiteDeTareasException(500));

        mvc.perform(post("/api/tareas").contentType(MediaType.APPLICATION_JSON).content("{\"titulo\":\"Otra\"}"))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void completarResponde200ConLaTareaCompletada() throws Exception {
        when(inputPort.completarTarea("t-1")).thenReturn(new Tarea("t-1", "Taller", true, CREADA));

        mvc.perform(patch("/api/tareas/t-1/completar"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.completada").value(true));
    }

    @Test
    void completarInexistenteResponde404() throws Exception {
        when(inputPort.completarTarea("nada")).thenThrow(new TareaNoEncontradaException());

        mvc.perform(patch("/api/tareas/nada/completar"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.detail").value("Tarea no encontrada"));
    }

    @Test
    void eliminarResponde204() throws Exception {
        mvc.perform(delete("/api/tareas/t-1"))
            .andExpect(status().isNoContent());
        verify(inputPort).eliminarTarea("t-1");
    }

    @Test
    void eliminarInexistenteResponde404() throws Exception {
        doThrow(new TareaNoEncontradaException()).when(inputPort).eliminarTarea("nada");

        mvc.perform(delete("/api/tareas/nada"))
            .andExpect(status().isNotFound());
    }

    @Test
    void lasRespuestasLlevanCabecerasDeSeguridad() throws Exception {
        when(inputPort.listarTareas()).thenReturn(List.of());

        mvc.perform(get("/api/tareas"))
            .andExpect(status().isOk())
            .andExpect(header().string("Content-Security-Policy", CabecerasSeguridadFilter.CSP))
            .andExpect(header().string("X-Content-Type-Options", "nosniff"))
            .andExpect(header().string("X-Frame-Options", "DENY"))
            .andExpect(header().string("Referrer-Policy", "no-referrer"))
            .andExpect(header().string("Cache-Control", "no-store"));
    }

    @Test
    void otroOrigenNoRecibePermisoCors() throws Exception {
        when(inputPort.listarTareas()).thenReturn(List.of());

        mvc.perform(get("/api/tareas").header("Origin", "https://otro-sitio.example"))
            .andExpect(header().doesNotExist("Access-Control-Allow-Origin"));

        mvc.perform(options("/api/tareas/t-1")
                .header("Origin", "https://otro-sitio.example")
                .header("Access-Control-Request-Method", "DELETE"))
            .andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
    }
}
