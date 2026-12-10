package com.acopiolimpio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;
import org.junit.jupiter.api.Test;

/** DATABASE_URL de Render y de Neon → propiedades de Spring (ACO-RT-03). */
class ConexionBaseDeDatosTest {

    @Test
    void direccionInternaDeRenderSinPuerto() {
        Map<String, String> p = ConexionBaseDeDatos.desdeUrl("postgresql://acopio:s3cr%40to@dpg-abc123-a/acopio");
        assertEquals("jdbc:postgresql://dpg-abc123-a:5432/acopio", p.get("spring.datasource.url"));
        assertEquals("acopio", p.get("spring.datasource.username"));
        assertEquals("s3cr@to", p.get("spring.datasource.password"));
    }

    @Test
    void direccionDeNeonConPuertoYOpciones() {
        Map<String, String> p = ConexionBaseDeDatos.desdeUrl(
                "postgresql://hugo:clave@ep-frio-1.us-east-1.aws.neon.tech:5432/acopio?sslmode=require");
        assertEquals("jdbc:postgresql://ep-frio-1.us-east-1.aws.neon.tech:5432/acopio?sslmode=require",
                p.get("spring.datasource.url"));
    }

    @Test
    void sinDireccionSeQuedaConH2() {
        assertTrue(ConexionBaseDeDatos.desdeUrl(null).isEmpty());
        assertTrue(ConexionBaseDeDatos.desdeUrl("  ").isEmpty());
    }
}
