package com.tareas.adapter.in.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.tareas.domain.model.Tarea;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class ApiIntegracionTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void flujoCompletoDeUnaTarea() throws Exception {
        String creada = mvc.perform(post("/api/tareas")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"titulo\":\"  Taller de integrales  \"}"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.titulo").value("Taller de integrales"))
            .andReturn().getResponse().getContentAsString();
        String id = JsonPath.read(creada, "$.id");

        mvc.perform(get("/api/tareas/pendientes"))
            .andExpect(jsonPath("$[*].id", Matchers.hasItem(id)));

        mvc.perform(patch("/api/tareas/{id}/completar", id))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.completada").value(true));

        mvc.perform(get("/api/tareas/pendientes"))
            .andExpect(jsonPath("$[*].id", Matchers.not(Matchers.hasItem(id))));

        mvc.perform(delete("/api/tareas/{id}", id)).andExpect(status().isNoContent());
        mvc.perform(delete("/api/tareas/{id}", id)).andExpect(status().isNotFound());
        mvc.perform(patch("/api/tareas/{id}/completar", id)).andExpect(status().isNotFound());

        mvc.perform(get("/api/tareas"))
            .andExpect(jsonPath("$[*].id", Matchers.not(Matchers.hasItem(id))));
    }

    @Test
    void titulosInvalidosResponden400() throws Exception {
        String[] cuerpos = {
            "{}",
            "{\"titulo\":null}",
            "{\"titulo\":\"   \"}",
            "{\"titulo\":\"linea\\nnueva\"}",
            "{\"titulo\":\"" + "a".repeat(Tarea.TITULO_MAXIMO + 1) + "\"}"
        };
        for (String cuerpo : cuerpos) {
            mvc.perform(post("/api/tareas").contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").isString());
        }
    }
}
