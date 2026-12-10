package com.acopiolimpio;

import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/**
 * Base para las pruebas de integración y de punta a punta. Si existe la variable
 * PRUEBAS_DATABASE_URL (GitHub Actions la pone con un PostgreSQL de verdad), se usa esa base;
 * si no, H2 en memoria imitando a PostgreSQL.
 */
public abstract class BaseDePruebas {

    public static final String CLAVE = "clave-de-prueba";

    @DynamicPropertySource
    static void baseDeDatos(DynamicPropertyRegistry registro) {
        ConexionBaseDeDatos.desdeUrl(System.getenv("PRUEBAS_DATABASE_URL"))
                .forEach((propiedad, valor) -> registro.add(propiedad, () -> valor));
    }

    /** JSON de un pedido válido; cada prueba cambia el nombre. */
    public static String pedidoJson(String nombre) {
        return """
                {"nombre":"%s","rol":"Administración","condominio":"Condominio Las Palmas",
                 "viviendas":120,"whatsapp":"+591 700 12345","comentario":"","acepta":true,"sitio":""}
                """.formatted(nombre);
    }
}
