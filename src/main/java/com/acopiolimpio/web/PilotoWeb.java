package com.acopiolimpio.web;

import com.acopiolimpio.controlador.PilotoControlador;
import com.acopiolimpio.modelo.SolicitudPiloto;
import java.util.ArrayList;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * El formulario «Pedí un piloto» (POST) y el panel de registros (GET con la clave en el
 * encabezado X-Clave).
 */
@RestController
public class PilotoWeb {

    private PilotoControlador pilotos;

    public PilotoWeb(PilotoControlador pilotos) {
        this.pilotos = pilotos;
    }

    @PostMapping("/api/pilotos")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> registrar(@RequestBody SolicitudPiloto solicitud) {
        int id = pilotos.registrar(solicitud);
        return Map.of("ok", true, "id", id);
    }

    @GetMapping("/api/pilotos")
    public ArrayList<SolicitudPiloto> listar(@RequestHeader(value = "X-Clave", required = false) String clave) {
        return pilotos.listar(clave);
    }
}
