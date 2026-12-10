package com.acopiolimpio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.acopiolimpio.controlador.CalculadoraControlador;
import com.acopiolimpio.modelo.Estimacion;
import org.junit.jupiter.api.Test;

/** Las cifras de la lámina 8 y los casos límite (ACO-RF-01 a 04). */
class CalculadoraControladorTest {

    private final CalculadoraControlador calculadora = new CalculadoraControlador();

    @Test
    void escenarioDeLaPresentacion() {
        // 100 viviendas, la mitad separa 1,8 kg → 90 kg → 9 m³ → 548,1 kWh/mes (lámina 8)
        Estimacion e = calculadora.calcular(100, 50, 1.8, 100, 10);
        assertEquals(50, e.hogaresQueSeparan());
        assertEquals(90, e.kgPorDia());
        assertEquals(9, e.biogasM3PorDia());
        assertEquals(18.27, e.kwhPorDia());
        assertEquals(548.1, e.kwhPorMes());
        assertEquals(548.1, e.bsPorMes());
    }

    @Test
    void horasDeLuzConUnKilowattDeFocos() {
        // 100 focos de 10 W = 1 kW → 18,27 kWh / 1 kW = 18,27 horas
        Estimacion e = calculadora.calcular(100, 50, 1.8, 100, 10);
        assertEquals(1, e.cargaKw());
        assertEquals(18.27, e.horasDeLuz());
        assertFalse(e.cubreTodoElDia());
        assertEquals(0, e.sobranteKwhPorDia());
    }

    @Test
    void siAlcanzaParaTodoElDiaMuestraElSobrante() {
        // 0,5 kW × 24 h = 12 kWh; sobran 18,27 − 12 = 6,27 kWh
        Estimacion e = calculadora.calcular(100, 50, 1.8, 50, 10);
        assertTrue(e.cubreTodoElDia());
        assertEquals(24, e.horasDeLuz());
        assertEquals(6.27, e.sobranteKwhPorDia());
    }

    @Test
    void metaMinimaDelPiloto() {
        // 0,5 kg por vivienda: 25 kg → 2,5 m³ → 152,25 kWh/mes
        Estimacion e = calculadora.calcular(100, 50, 0.5, 100, 10);
        assertEquals(25, e.kgPorDia());
        assertEquals(2.5, e.biogasM3PorDia());
        assertEquals(152.25, e.kwhPorMes());
    }

    @Test
    void sinFocosNoCalculaHoras() {
        Estimacion e = calculadora.calcular(100, 50, 1.8, 0, 10);
        assertEquals(0, e.horasDeLuz());
        assertFalse(e.cubreTodoElDia());
    }

    @Test
    void rechazaValoresFueraDeRango() {
        assertThrows(IllegalArgumentException.class, () -> calculadora.calcular(0, 50, 1.8, 100, 10));
        assertThrows(IllegalArgumentException.class, () -> calculadora.calcular(100, 101, 1.8, 100, 10));
        assertThrows(IllegalArgumentException.class, () -> calculadora.calcular(100, 50, 0, 100, 10));
        assertThrows(IllegalArgumentException.class, () -> calculadora.calcular(100, 50, 1.8, -1, 10));
        assertThrows(IllegalArgumentException.class, () -> calculadora.calcular(100, 50, 1.8, 100, 0));
    }
}
