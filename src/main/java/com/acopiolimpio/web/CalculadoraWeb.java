package com.acopiolimpio.web;

import com.acopiolimpio.controlador.CalculadoraControlador;
import com.acopiolimpio.modelo.Estimacion;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * La ruta que usa la calculadora de la página:
 * {@code GET /api/calcular?viviendas=100&participacion=50&kgPorVivienda=1.8&focos=100&wattsPorFoco=10}
 */
@RestController
public class CalculadoraWeb {

    private CalculadoraControlador calculadora;

    public CalculadoraWeb(CalculadoraControlador calculadora) {
        this.calculadora = calculadora;
    }

    @GetMapping("/api/calcular")
    public Estimacion calcular(
            @RequestParam(defaultValue = "100") int viviendas,
            @RequestParam(defaultValue = "50") int participacion,
            @RequestParam(defaultValue = "1.8") double kgPorVivienda,
            @RequestParam(defaultValue = "100") int focos,
            @RequestParam(defaultValue = "10") int wattsPorFoco) {
        return calculadora.calcular(viviendas, participacion, kgPorVivienda, focos, wattsPorFoco);
    }
}
