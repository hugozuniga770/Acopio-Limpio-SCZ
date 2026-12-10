package com.acopiolimpio.controlador;

import com.acopiolimpio.modelo.Estimacion;
import org.springframework.stereotype.Component;

/**
 * Las fórmulas de la calculadora: viviendas → kg → biogás → kWh → bolivianos → horas de luz.
 * Los factores son los de la Entrega 2 y están por validar en el piloto.
 */
@Component
public class CalculadoraControlador {

    /** m³ de biogás por kg de orgánicos (referencia: Tiquipaya, Bolivia). */
    public static final double M3_BIOGAS_POR_KG = 0.1;
    /** Energía de 1 m³ de biogás, en kWh. */
    public static final double KWH_POR_M3 = 5.8;
    /** Parte de esa energía que el generador convierte en electricidad. */
    public static final double EFICIENCIA_ELECTRICA = 0.35;
    /** Precio de referencia de la electricidad, en Bs por kWh. */
    public static final double BS_POR_KWH = 1.0;
    public static final int DIAS_POR_MES = 30;
    public static final int HORAS_POR_DIA = 24;

    /**
     * Calcula el escenario. Rechaza valores fuera de rango con un mensaje claro.
     *
     * @param focos        cantidad de focos de las áreas comunes (0 = no calcular horas de luz)
     * @param wattsPorFoco potencia de cada foco
     */
    public Estimacion calcular(int viviendas, int participacion, double kgPorVivienda, int focos, int wattsPorFoco) {
        validar(viviendas, 1, 5000, "Las viviendas deben estar entre 1 y 5000.");
        validar(participacion, 0, 100, "La participación debe estar entre 0 y 100 %.");
        validar(kgPorVivienda, 0.1, 5, "Los kg por vivienda deben estar entre 0,1 y 5.");
        validar(focos, 0, 5000, "Los focos deben estar entre 0 y 5000.");
        validar(wattsPorFoco, 1, 500, "Los watts por foco deben estar entre 1 y 500.");

        double hogares = viviendas * participacion / 100.0;
        double kgPorDia = hogares * kgPorVivienda;
        double biogas = kgPorDia * M3_BIOGAS_POR_KG;
        double kwhPorDia = biogas * KWH_POR_M3 * EFICIENCIA_ELECTRICA;
        double kwhPorMes = kwhPorDia * DIAS_POR_MES;
        double bsPorMes = kwhPorMes * BS_POR_KWH;

        double cargaKw = focos * wattsPorFoco / 1000.0;
        double horas = cargaKw > 0 ? kwhPorDia / cargaKw : 0;
        boolean cubreTodoElDia = cargaKw > 0 && horas >= HORAS_POR_DIA;
        double sobrante = cubreTodoElDia ? kwhPorDia - cargaKw * HORAS_POR_DIA : 0;

        return new Estimacion(viviendas, participacion, kgPorVivienda,
                redondear(hogares), redondear(kgPorDia), redondear(biogas),
                redondear(kwhPorDia), redondear(kwhPorMes), redondear(bsPorMes),
                redondear(cargaKw), redondear(Math.min(horas, HORAS_POR_DIA)), cubreTodoElDia, redondear(sobrante));
    }

    private static void validar(double valor, double minimo, double maximo, String mensaje) {
        if (Double.isNaN(valor) || valor < minimo || valor > maximo) {
            throw new IllegalArgumentException(mensaje);
        }
    }

    /** Dos decimales: suficiente para mostrar y evita 548.0999999. */
    private static double redondear(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }
}
