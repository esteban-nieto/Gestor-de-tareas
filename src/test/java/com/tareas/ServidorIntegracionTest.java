package com.tareas;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import com.tareas.application.port.in.InputPort;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ServidorIntegracionTest {

    @Autowired
    private TestRestTemplate rest;

    @MockitoBean
    private InputPort inputPort;

    @Test
    void laPaginaDeInicioSeSirveSinScriptsEnLinea() {
        ResponseEntity<String> respuesta = rest.getForEntity("/", String.class);

        assertThat(respuesta.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(respuesta.getBody()).contains("Mis tareas").contains("<script src=\"app.js\"></script>");
        assertThat(respuesta.getBody()).doesNotContain("<script>");
        assertThat(respuesta.getHeaders().getFirst("Content-Security-Policy")).contains("script-src 'self'");
    }

    @Test
    void elScriptDelFrontendSeSirve() {
        ResponseEntity<String> respuesta = rest.getForEntity("/app.js", String.class);

        assertThat(respuesta.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(respuesta.getBody()).contains("/api/tareas");
    }

    @Test
    void unErrorInternoNoFiltraDetalles() {
        when(inputPort.listarTareas()).thenThrow(new IllegalStateException("detalle-interno-secreto"));

        ResponseEntity<String> respuesta = rest.getForEntity("/api/tareas", String.class);

        assertThat(respuesta.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(respuesta.getBody())
            .doesNotContain("detalle-interno-secreto")
            .doesNotContain("IllegalStateException")
            .doesNotContain("trace");
    }
}
