package com.acopiolimpio.unitarias;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.acopiolimpio.ConexionBaseDeDatos;
import java.util.Map;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** Unitarias: DATABASE_URL de Render y de Neon → propiedades de Spring (ACO-RT-03). */
@Tag("unitaria")
class ConexionBaseDeDatosTest {

    @Test
    void direccionInternaDeRenderSinPuerto() {
        Map<String, String> p = ConexionBaseDeDatos.desdeUrl("postgresql://acopio:s3cr%40to@dpg-abc123-a/acopio");
        assertEquals("jdbc:postgresql://dpg-abc123-a:5432/acopio", p.get("spring.datasource.url"));
        assertEquals("acopio", p.get("spring.datasource.username"));
        assertEquals("s3cr@to", p.get("spring.datasource.password"));
        assertEquals("org.postgresql.Driver", p.get("spring.datasource.driver-class-name"));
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

    @Test
    void unaDireccionSinUsuarioAvisaClaro() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> ConexionBaseDeDatos.desdeUrl("postgresql://servidor/base"));
        assertEquals("DATABASE_URL no tiene la forma postgresql://usuario:clave@servidor/base", error.getMessage());
    }
}
