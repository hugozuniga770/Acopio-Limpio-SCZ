package com.acopiolimpio.e2e;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.acopiolimpio.BaseDePruebas;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * De punta a punta: el servidor de verdad (Tomcat en un puerto libre) y pedidos HTTP reales,
 * como los haría el navegador. Recorre lo que hace un visitante y lo que hace el equipo.
 */
@Tag("e2e")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class RecorridoCompletoTest extends BaseDePruebas {

    private static final HttpClient NAVEGADOR = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();

    @Value("${local.server.port}")
    private int puerto;

    @Autowired
    private JdbcTemplate jdbc;

    @BeforeEach
    void limpiar() {
        jdbc.update("DELETE FROM solicitud_piloto");
    }

    private HttpResponse<String> pedir(String metodo, String ruta, String cuerpo, String... encabezados) throws Exception {
        HttpRequest.Builder pedido = HttpRequest.newBuilder(URI.create("http://localhost:" + puerto + ruta))
                .timeout(Duration.ofSeconds(20))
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
        assertTrue(m.find(), "no se encontró " + patron);
        return m.group(1);
    }

    @Test
    void unVisitanteCalculaPideUnPilotoYLoCancela() throws Exception {
        HttpResponse<String> pagina = pedir("GET", "/", null);
        assertEquals(200, pagina.statusCode());
        assertTrue(pagina.body().contains("id=\"calculadora\"") && pagina.body().contains("id=\"form-piloto\""));

        HttpResponse<String> calculo = pedir("GET",
                "/api/calcular?viviendas=100&participacion=50&kgPorVivienda=1.8&focos=100&wattsPorFoco=10", null);
        assertEquals(200, calculo.statusCode());
        assertTrue(calculo.body().contains("\"kwhPorMes\":548.1"), calculo.body());

        HttpResponse<String> enviado = pedir("POST", "/api/pilotos", pedidoJson("Visitante de la feria"));
        assertEquals(201, enviado.statusCode(), enviado.body());
        String id = extraer(enviado.body(), "\"id\":(\\d+)");
        String codigo = extraer(enviado.body(), "\"codigo\":\"([0-9a-f]{32})\"");
        assertEquals(1, jdbc.queryForObject("SELECT COUNT(*) FROM solicitud_piloto", Integer.class));

        HttpResponse<String> cancelado = pedir("DELETE", "/api/pilotos/" + id, null, "X-Codigo", codigo);
        assertEquals(200, cancelado.statusCode(), cancelado.body());
        assertEquals(0, jdbc.queryForObject("SELECT COUNT(*) FROM solicitud_piloto", Integer.class));
    }

    @Test
    void elEquipoVeLosPedidosEnElPanelYLosBorra() throws Exception {
        assertEquals(200, pedir("GET", "/admin.html", null).statusCode());
        String uno = extraer(pedir("POST", "/api/pilotos", pedidoJson("Ana")).body(), "\"id\":(\\d+)");
        String dos = extraer(pedir("POST", "/api/pilotos", pedidoJson("Luis")).body(), "\"id\":(\\d+)");

        assertEquals(403, pedir("GET", "/api/pilotos", null, "X-Clave", "adivinando").statusCode());
        HttpResponse<String> lista = pedir("GET", "/api/pilotos", null, "X-Clave", CLAVE);
        assertEquals(200, lista.statusCode());
        assertTrue(lista.body().contains("\"Ana\"") && lista.body().contains("\"Luis\""));
        assertFalse(lista.body().contains("codigo_hash"), "la huella no sale de la base");

        assertEquals(200, pedir("DELETE", "/api/pilotos/" + uno, null, "X-Clave", CLAVE).statusCode());
        assertEquals(200, pedir("DELETE", "/api/pilotos/" + dos, null, "X-Clave", CLAVE).statusCode());
        assertEquals("[]", pedir("GET", "/api/pilotos", null, "X-Clave", CLAVE).body());
    }

    @Test
    void todosLosArchivosQueUsanLasPaginasExisten() throws Exception {
        Set<String> archivos = new LinkedHashSet<>();
        for (String pagina : new String[] {"/index.html", "/admin.html"}) {
            Matcher m = Pattern.compile("(?:src|href)=\"([^\"#:]+)\"").matcher(pedir("GET", pagina, null).body());
            while (m.find()) {
                archivos.add("/" + m.group(1).replaceFirst("^/", ""));
            }
        }
        assertTrue(archivos.size() >= 9, "se esperaban al menos 9 archivos: " + archivos);
        for (String archivo : archivos) {
            HttpResponse<String> respuesta = pedir("GET", archivo, null);
            assertEquals(200, respuesta.statusCode(), archivo);
            assertFalse(respuesta.body().isBlank(), archivo + " está vacío");
            // El navegador debe preguntar en cada visita si el archivo cambió; si no, después de una
            // publicación alguien podría quedarse con el JS o el CSS viejo.
            assertTrue(respuesta.headers().firstValue("Cache-Control").orElse("").contains("no-cache"),
                    archivo + " no tiene Cache-Control: no-cache");
            String fecha = respuesta.headers().firstValue("Last-Modified").orElseThrow();
            assertEquals(304, pedir("GET", archivo, null, "If-Modified-Since", fecha).statusCode(),
                    archivo + " debería responder 304 si no cambió");
        }
    }
}
