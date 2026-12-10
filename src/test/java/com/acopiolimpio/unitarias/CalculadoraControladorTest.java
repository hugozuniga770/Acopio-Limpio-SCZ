package com.acopiolimpio.unitarias;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.acopiolimpio.controlador.CalculadoraControlador;
import com.acopiolimpio.modelo.Estimacion;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

/**
 * Unitarias: las fórmulas sin servidor ni base. Escenario de la lámina 8 = 100 viviendas,
 * 50 %, 1,8 kg, 100 focos de 10 W (ACO-RF-01 a 04).
 */
@Tag("unitaria")
class CalculadoraControladorTest {

    private final CalculadoraControlador calculadora = new CalculadoraControlador();

    private Estimacion escenario() {
        return calculadora.calcular(100, 50, 1.8, 100, 10);
    }

    private static void rechaza(Executable accion, String mensaje) {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class, accion);
        assertEquals(mensaje, error.getMessage());
    }

    @Test
    void laMitadDeCienViviendasSepara() {
        assertEquals(50, escenario().hogaresQueSeparan());
    }

    @Test
    void cincuentaHogaresPor18KgSon90Kg() {
        assertEquals(90, escenario().kgPorDia());
    }

    @Test
    void noventaKgDan9M3DeBiogas() {
        assertEquals(9, escenario().biogasM3PorDia());
    }

    @Test
    void nueveM3Dan1827KwhAlDia() {
        // 9 × 5,8 × 0,35 = 18,27
        assertEquals(18.27, escenario().kwhPorDia());
    }

    @Test
    void alMesSon5481Kwh() {
        assertEquals(548.1, escenario().kwhPorMes());
    }

    @Test
    void elValorDeReferenciaEsUnBolivianoPorKwh() {
        assertEquals(548.1, escenario().bsPorMes());
    }

    @Test
    void cienFocosDe10WSonUnKilowatt() {
        assertEquals(1, escenario().cargaKw());
    }

    @Test
    void unKilowattDeFocosDa1827HorasDeLuz() {
        Estimacion e = escenario();
        assertEquals(18.27, e.horasDeLuz());
        assertFalse(e.cubreTodoElDia());
        assertEquals(0, e.sobranteKwhPorDia());
    }

    @Test
    void siAlcanzaParaTodoElDiaMuestraLoQueSobra() {
        // 50 focos de 10 W = 0,5 kW × 24 h = 12 kWh; sobran 18,27 − 12 = 6,27
        Estimacion e = calculadora.calcular(100, 50, 1.8, 50, 10);
        assertTrue(e.cubreTodoElDia());
        assertEquals(24, e.horasDeLuz());
        assertEquals(6.27, e.sobranteKwhPorDia());
    }

    @Test
    void metaMinimaDelPilotoDa15225KwhAlMes() {
        Estimacion e = calculadora.calcular(100, 50, 0.5, 100, 10);
        assertEquals(25, e.kgPorDia());
        assertEquals(2.5, e.biogasM3PorDia());
        assertEquals(152.25, e.kwhPorMes());
    }

    @Test
    void sinFocosNoCalculaHoras() {
        Estimacion e = calculadora.calcular(100, 50, 1.8, 0, 10);
        assertEquals(0, e.cargaKw());
        assertEquals(0, e.horasDeLuz());
        assertFalse(e.cubreTodoElDia());
    }

    @Test
    void sinParticipacionTodoDaCero() {
        Estimacion e = calculadora.calcular(100, 0, 1.8, 100, 10);
        assertAll(
                () -> assertEquals(0, e.kgPorDia()),
                () -> assertEquals(0, e.kwhPorMes()),
                () -> assertEquals(0, e.horasDeLuz()));
    }

    @Test
    void conTodosSeparandoSeDuplica() {
        assertEquals(1096.2, calculadora.calcular(100, 100, 1.8, 100, 10).kwhPorMes());
    }

    @Test
    void elDobleDeViviendasDaElDobleDeEnergia() {
        assertEquals(escenario().kwhPorMes() * 2, calculadora.calcular(200, 50, 1.8, 100, 10).kwhPorMes(), 0.01);
    }

    @Test
    void devuelveLosDatosQueRecibio() {
        Estimacion e = calculadora.calcular(80, 60, 1.2, 40, 15);
        assertAll(
                () -> assertEquals(80, e.viviendas()),
                () -> assertEquals(60, e.participacion()),
                () -> assertEquals(1.2, e.kgPorVivienda()));
    }

    @Test
    void redondeaADosDecimales() {
        Estimacion e = calculadora.calcular(7, 33, 1.3, 3, 7);
        for (double valor : new double[] {e.hogaresQueSeparan(), e.kgPorDia(), e.biogasM3PorDia(), e.kwhPorDia(),
                e.kwhPorMes(), e.bsPorMes(), e.horasDeLuz()}) {
            assertEquals(valor, Math.round(valor * 100) / 100.0, 1e-9);
        }
    }

    @Test
    void aceptaLosLimites() {
        assertAll(
                () -> assertDoesNotThrow(() -> calculadora.calcular(1, 0, 0.1, 0, 1)),
                () -> assertDoesNotThrow(() -> calculadora.calcular(5000, 100, 5, 5000, 500)));
    }

    @Test
    void rechazaViviendasFueraDeRango() {
        rechaza(() -> calculadora.calcular(0, 50, 1.8, 100, 10), "Las viviendas deben estar entre 1 y 5000.");
        rechaza(() -> calculadora.calcular(5001, 50, 1.8, 100, 10), "Las viviendas deben estar entre 1 y 5000.");
    }

    @Test
    void rechazaParticipacionFueraDeRango() {
        rechaza(() -> calculadora.calcular(100, -1, 1.8, 100, 10), "La participación debe estar entre 0 y 100 %.");
        rechaza(() -> calculadora.calcular(100, 101, 1.8, 100, 10), "La participación debe estar entre 0 y 100 %.");
    }

    @Test
    void rechazaKgFueraDeRangoOInvalidos() {
        String mensaje = "Los kg por vivienda deben estar entre 0,1 y 5.";
        rechaza(() -> calculadora.calcular(100, 50, 0.05, 100, 10), mensaje);
        rechaza(() -> calculadora.calcular(100, 50, 5.1, 100, 10), mensaje);
        rechaza(() -> calculadora.calcular(100, 50, Double.NaN, 100, 10), mensaje);
    }

    @Test
    void rechazaFocosYWattsFueraDeRango() {
        rechaza(() -> calculadora.calcular(100, 50, 1.8, -1, 10), "Los focos deben estar entre 0 y 5000.");
        rechaza(() -> calculadora.calcular(100, 50, 1.8, 100, 0), "Los watts por foco deben estar entre 1 y 500.");
        rechaza(() -> calculadora.calcular(100, 50, 1.8, 100, 501), "Los watts por foco deben estar entre 1 y 500.");
    }

    @Test
    void losFactoresSonLosDeLaEntrega2() {
        assertAll(
                () -> assertEquals(0.1, CalculadoraControlador.M3_BIOGAS_POR_KG),
                () -> assertEquals(5.8, CalculadoraControlador.KWH_POR_M3),
                () -> assertEquals(0.35, CalculadoraControlador.EFICIENCIA_ELECTRICA),
                () -> assertEquals(1.0, CalculadoraControlador.BS_POR_KWH),
                () -> assertEquals(30, CalculadoraControlador.DIAS_POR_MES));
    }
}
