package com.acopiolimpio.envivo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * En vivo: prueba la página publicada en Render (variable ACOPIO_URL). No se corre con las demás;
 * la corre el robot .github/workflows/en-vivo.yml. El pedido de prueba se borra al final con su código.
 */
@Tag("en-vivo")
class PruebaEnVivoTest {

    private static final String BASE = System.getenv().getOrDefault("ACOPIO_URL", "").replaceAll("/+$", "");
    private static final HttpClient NAVEGADOR = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(30)).followRedirects(HttpClient.Redirect.NORMAL).build();

    private static HttpResponse<String> pedir(String metodo, String ruta, String cuerpo, String... encabezados)
            throws Exception {
        assumeTrue(!BASE.isEmpty(), "Falta la variable ACOPIO_URL");
        HttpRequest.Builder pedido = HttpRequest.newBuilder(URI.create(BASE + ruta))
                .timeout(Duration.ofSeconds(120)) // Render gratis tarda ~1 minuto en despertar
                .method(metodo, cuerpo == null ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofString(cuerpo));
        if (cuerpo != null) {
            pedido.header("Content-Type", "application/json");
        }
        for (int i = 0; i < encabezados.length; i += 2) {
            pedido.header(encabezados[i], encabezados[i + 1]);
        }
        return NAVEGADOR.send(pedido.build(), HttpResponse.BodyHandlers.ofString());
    }

    private static String extraer(String texto, String patron) {
        Matcher m = Pattern.compile(patron).matcher(texto);
        assertTrue(m.find(), "no se encontró " + patron + " en " + texto);
        return m.group(1);
    }

    @Test
    void laPaginaYLaSaludResponden() throws Exception {
        HttpResponse<String> salud = pedir("GET", "/api/salud", null);
        assertEquals(200, salud.statusCode(), salud.body());
        HttpResponse<String> pagina = pedir("GET", "/", null);
        assertEquals(200, pagina.statusCode());
        assertTrue(pagina.body().contains("Acopio Limpio SCZ"));
    }

    @Test
    void laCalculadoraDaLasCifrasDeLaLamina8() throws Exception {
        HttpResponse<String> calculo = pedir("GET",
                "/api/calcular?viviendas=100&participacion=50&kgPorVivienda=1.8&focos=100&wattsPorFoco=10", null);
        assertEquals(200, calculo.statusCode());
        assertTrue(calculo.body().contains("\"kwhPorMes\":548.1"), calculo.body());
    }

    @Test
    void unPedidoDePruebaSeGuardaEnLaBaseYSeBorra() throws Exception {
        String json = """
                {"nombre":"Prueba automática (se borra sola)","rol":"Otro","condominio":"Prueba de GitHub Actions",
                 "viviendas":1,"whatsapp":"70000000","comentario":"","acepta":true,"sitio":""}
                """;
        HttpResponse<String> enviado = pedir("POST", "/api/pilotos", json);
        assertEquals(201, enviado.statusCode(), enviado.body());
        String id = extraer(enviado.body(), "\"id\":(\\d+)");
        String codigo = extraer(enviado.body(), "\"codigo\":\"([0-9a-f]{32})\"");

        assertEquals(403, pedir("DELETE", "/api/pilotos/" + id, null, "X-Codigo", "0".repeat(32)).statusCode());
        assertEquals(200, pedir("DELETE", "/api/pilotos/" + id, null, "X-Codigo", codigo).statusCode());
        assertEquals(404, pedir("DELETE", "/api/pilotos/" + id, null, "X-Codigo", codigo).statusCode());
    }
}
