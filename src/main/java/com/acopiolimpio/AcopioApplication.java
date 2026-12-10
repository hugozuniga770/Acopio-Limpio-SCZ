package com.acopiolimpio;

import java.util.Map;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada. Si existe la variable DATABASE_URL (Render la pone sola), se conecta a
 * PostgreSQL en la nube; si no, usa H2 en memoria para probar en la compu.
 */
@SpringBootApplication
public class AcopioApplication {

    public static void main(String[] args) {
        Map<String, String> conexion = ConexionBaseDeDatos.desdeUrl(System.getenv("DATABASE_URL"));
        conexion.forEach(System::setProperty);
        SpringApplication.run(AcopioApplication.class, args);
    }
}
