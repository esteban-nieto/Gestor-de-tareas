package com.tareas;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.stereotype.Controller;
import org.springframework.http.ResponseEntity;
import org.springframework.http.MediaType;
import org.springframework.http.HttpStatus;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@SpringBootApplication
public class TareasApplication {
    public static void main(String[] args) {
        SpringApplication.run(TareasApplication.class, args);
    }

    @Controller
    public static class IndexController {
        @GetMapping(value = "/", produces = MediaType.TEXT_HTML_VALUE)
        public ResponseEntity<String> index() {
            try {
                Path path = Paths.get("src/main/static/index.html");
                if (!Files.exists(path)) {
                    path = Paths.get(IndexController.class.getClassLoader().getResource("static/index.html").toURI());
                }
                String html = Files.readString(path);
                return ResponseEntity.ok().body(html);
            } catch (IOException | URISyntaxException e) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("<h1>Error loading page</h1><p>Could not load index.html</p>");
            }
        }
    }
}