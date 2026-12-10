package com.acopiolimpio;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Render (y Neon) dan la base como {@code postgresql://usuario:clave@servidor:puerto/base}.
 * Java necesita {@code jdbc:postgresql://servidor:puerto/base} con el usuario y la clave aparte.
 */
public final class ConexionBaseDeDatos {

    private static final int PUERTO_POSTGRES = 5432;

    private ConexionBaseDeDatos() {
    }

    /** Devuelve las propiedades spring.datasource.* o un mapa vacío si no hay dirección. */
    public static Map<String, String> desdeUrl(String databaseUrl) {
        Map<String, String> propiedades = new LinkedHashMap<>();
        if (databaseUrl == null || databaseUrl.isBlank()) {
            return propiedades;
        }
        URI uri = URI.create(databaseUrl.trim());
        if (uri.getHost() == null || uri.getRawUserInfo() == null) {
            throw new IllegalArgumentException("DATABASE_URL no tiene la forma postgresql://usuario:clave@servidor/base");
        }
        String[] usuarioYClave = uri.getRawUserInfo().split(":", 2);
        int puerto = uri.getPort() == -1 ? PUERTO_POSTGRES : uri.getPort();
        String consulta = uri.getRawQuery() == null ? "" : "?" + uri.getRawQuery();

        propiedades.put("spring.datasource.url",
                "jdbc:postgresql://" + uri.getHost() + ":" + puerto + uri.getRawPath() + consulta);
        propiedades.put("spring.datasource.username", decodificar(usuarioYClave[0]));
        propiedades.put("spring.datasource.password", usuarioYClave.length > 1 ? decodificar(usuarioYClave[1]) : "");
        propiedades.put("spring.datasource.driver-class-name", "org.postgresql.Driver");
        return propiedades;
    }

    private static String decodificar(String texto) {
        return URLDecoder.decode(texto, StandardCharsets.UTF_8);
    }
}
