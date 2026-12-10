package com.acopiolimpio.web;

import com.acopiolimpio.controlador.PilotoControlador;
import com.acopiolimpio.modelo.PedidoRegistrado;
import com.acopiolimpio.modelo.SolicitudPiloto;
import java.util.ArrayList;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * El formulario «Pedí un piloto» (POST), el panel de pedidos (GET con la clave en X-Clave)
 * y el borrado (DELETE con la clave o con el código del pedido en X-Codigo).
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
        PedidoRegistrado pedido = pilotos.registrar(solicitud);
        return Map.of("ok", true, "id", pedido.id(), "codigo", pedido.codigo());
    }

    @GetMapping("/api/pilotos")
    public ArrayList<SolicitudPiloto> listar(@RequestHeader(value = "X-Clave", required = false) String clave) {
        return pilotos.listar(clave);
    }

    @DeleteMapping("/api/pilotos/{id}")
    public Map<String, Object> borrar(@PathVariable int id,
            @RequestHeader(value = "X-Clave", required = false) String clave,
            @RequestHeader(value = "X-Codigo", required = false) String codigo) {
        pilotos.borrar(id, clave, codigo);
        return Map.of("ok", true);
    }
}
