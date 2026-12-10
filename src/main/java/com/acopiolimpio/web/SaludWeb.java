package com.acopiolimpio.web;

import com.acopiolimpio.repositorio.PilotoRepositorio;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Render visita {@code /api/salud} para saber si el servicio está vivo. También sirve para
 * comprobar que la base responde.
 */
@RestController
public class SaludWeb {

    private PilotoRepositorio repositorio;

    public SaludWeb(PilotoRepositorio repositorio) {
        this.repositorio = repositorio;
    }

    @GetMapping("/api/salud")
    public Map<String, Object> salud() {
        repositorio.contar();
        return Map.of("estado", "ok");
    }
}
