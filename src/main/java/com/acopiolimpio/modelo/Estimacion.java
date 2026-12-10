package com.acopiolimpio.modelo;

/**
 * Resultado de la calculadora para un condominio. Todo es teórico y antes de pérdidas.
 *
 * @param viviendas            viviendas del condominio
 * @param participacion        porcentaje de viviendas que separan lo orgánico (0 a 100)
 * @param kgPorVivienda        kg de orgánicos que separa cada vivienda participante por día
 * @param hogaresQueSeparan    viviendas × participación
 * @param kgPorDia             kg de orgánicos por día
 * @param biogasM3PorDia       m³ de biogás por día
 * @param kwhPorDia            kWh eléctricos por día (después del generador)
 * @param kwhPorMes            kWh eléctricos por mes (30 días)
 * @param bsPorMes             valor de esa energía en bolivianos
 * @param cargaKw              potencia de las luces de áreas comunes (focos × watts / 1000)
 * @param horasDeLuz           horas al día que esa energía mantiene prendidas esas luces
 * @param cubreTodoElDia       true si alcanza para las 24 horas
 * @param sobranteKwhPorDia    kWh que sobran después de las 24 horas de luz
 */
public record Estimacion(
        int viviendas,
        int participacion,
        double kgPorVivienda,
        double hogaresQueSeparan,
        double kgPorDia,
        double biogasM3PorDia,
        double kwhPorDia,
        double kwhPorMes,
        double bsPorMes,
        double cargaKw,
        double horasDeLuz,
        boolean cubreTodoElDia,
        double sobranteKwhPorDia) {
}
