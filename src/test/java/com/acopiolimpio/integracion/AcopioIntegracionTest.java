package com.acopiolimpio.integracion;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.acopiolimpio.BaseDePruebas;
import com.acopiolimpio.controlador.PilotoControlador;
import com.acopiolimpio.modelo.PedidoRegistrado;
import com.acopiolimpio.modelo.SolicitudPiloto;
import com.acopiolimpio.repositorio.PilotoRepositorio;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

/**
 * Integración: Spring completo + la base (PostgreSQL en GitHub Actions, H2 en la compu).
 * Prueba que las capas se hablen bien entre sí (ACO-RF-01 a 11, ACO-RT-03 y 04).
 */
@Tag("integracion")
@SpringBootTest
class AcopioIntegracionTest extends BaseDePruebas {

    @Autowired
    private WebApplicationContext contexto;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private PilotoRepositorio repositorio;

    @Autowired
    private PilotoControlador pilotos;

    private MockMvc web;

    @BeforeEach
    void preparar() {
        jdbc.update("DELETE FROM solicitud_piloto");
        web = MockMvcBuilders.webAppContextSetup(contexto).build();
    }

    private static String huella(String codigo) throws Exception {
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(codigo.getBytes(StandardCharsets.UTF_8)));
    }

    private static String extraer(String json, String patron) {
        Matcher m = Pattern.compile(patron).matcher(json);
        assertTrue(m.find(), "no se encontró " + patron + " en " + json);
        return m.group(1);
    }

    @Test
    void laTablaTieneTodasSusColumnas() {
        List<String> columnas = jdbc.execute((java.sql.Connection conexion) -> {
            List<String> nombres = new ArrayList<>();
            try (var sentencia = conexion.prepareStatement("SELECT * FROM solicitud_piloto WHERE 1 = 0")) {
                var meta = sentencia.executeQuery().getMetaData();
                for (int i = 1; i <= meta.getColumnCount(); i++) {
                    nombres.add(meta.getColumnLabel(i).toLowerCase());
                }
            }
            return nombres;
        });
        assertEquals(List.of("id", "nombre", "rol", "condominio", "viviendas", "whatsapp", "comentario", "creado_en",
                "codigo_hash"), columnas);
    }

    @Test
    void elRepositorioGuardaYLeeUnPedidoConSuFecha() {
        int id = repositorio.insertar("Ana", "Residente", "Torre Norte", 80, "70012345", "Hola", "abc");
        SolicitudPiloto leida = repositorio.listar().get(0);
        assertEquals(id, leida.id());
        assertEquals("Torre Norte", leida.condominio());
        assertEquals(80, leida.viviendas());
        assertNotNull(leida.creadoEn());
    }

    @Test
    void laListaVaDelMasNuevoAlMasViejo() {
        repositorio.insertar("Primero", "Residente", "X", null, "70012345", null, null);
        repositorio.insertar("Segundo", "Residente", "X", null, "70012345", null, null);
        assertEquals("Segundo", repositorio.listar().get(0).nombre());
        assertEquals(2, repositorio.contar());
    }

    @Test
    void borrarQuitaSoloEsaFila() {
        int uno = repositorio.insertar("Uno", "Residente", "X", null, "70012345", null, null);
        repositorio.insertar("Dos", "Residente", "X", null, "70012345", null, null);
        assertTrue(repositorio.borrar(uno));
        assertFalse(repositorio.borrar(uno));
        assertEquals(1, repositorio.contar());
        assertTrue(repositorio.huellaDelCodigo(uno).isEmpty());
    }

    @Test
    void enLaBaseSeGuardaLaHuellaYNoElCodigo() throws Exception {
        PedidoRegistrado r = pilotos.registrar(new SolicitudPiloto(null, "Ana", "Residente", "X", null, "70012345",
                null, true, null, null));
        String guardada = jdbc.queryForObject("SELECT codigo_hash FROM solicitud_piloto WHERE id = ?", String.class, r.id());
        assertEquals(huella(r.codigo()), guardada);
        assertNotEquals(r.codigo(), guardada);
    }

    @Test
    void apiCalcularDevuelveElEscenarioDeLaLamina8() throws Exception {
        web.perform(get("/api/calcular").param("viviendas", "100").param("participacion", "50")
                        .param("kgPorVivienda", "1.8").param("focos", "100").param("wattsPorFoco", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.kgPorDia").value(90.0))
                .andExpect(jsonPath("$.biogasM3PorDia").value(9.0))
                .andExpect(jsonPath("$.kwhPorMes").value(548.1))
                .andExpect(jsonPath("$.horasDeLuz").value(18.27));
    }

    @Test
    void apiCalcularConDatosMalosRespondeConMensaje() throws Exception {
        web.perform(get("/api/calcular").param("viviendas", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Las viviendas deben estar entre 1 y 5000."));
        web.perform(get("/api/calcular").param("viviendas", "muchas"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void apiPilotosGuardaListaConClaveYBorraConCodigo() throws Exception {
        String respuesta = web.perform(post("/api/pilotos").contentType(MediaType.APPLICATION_JSON).content(pedidoJson("Ana")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.ok").value(true))
                .andReturn().getResponse().getContentAsString();
        String id = extraer(respuesta, "\"id\":(\\d+)");
        String codigo = extraer(respuesta, "\"codigo\":\"([0-9a-f]{32})\"");

        web.perform(get("/api/pilotos")).andExpect(status().isForbidden());
        web.perform(get("/api/pilotos").header("X-Clave", CLAVE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].whatsapp").value("+59170012345"));
        web.perform(delete("/api/pilotos/" + id).header("X-Codigo", "0".repeat(32)))
                .andExpect(status().isForbidden());
        web.perform(delete("/api/pilotos/" + id).header("X-Codigo", codigo))
                .andExpect(status().isOk());
        web.perform(delete("/api/pilotos/" + id).header("X-Codigo", codigo))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("No existe ese pedido."));
    }

    @Test
    void apiPilotosRechazaDatosMalosSinGuardar() throws Exception {
        web.perform(post("/api/pilotos").contentType(MediaType.APPLICATION_JSON)
                        .content(pedidoJson("Ana").replace("\"acepta\":true", "\"acepta\":false")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Necesitamos tu permiso para escribirte por WhatsApp."));
        web.perform(post("/api/pilotos").contentType(MediaType.APPLICATION_JSON).content("{no es json"))
                .andExpect(status().isBadRequest());
        web.perform(post("/api/pilotos").contentType(MediaType.TEXT_PLAIN).content("hola"))
                .andExpect(status().isBadRequest());
        web.perform(delete("/api/pilotos/abc").header("X-Clave", CLAVE)).andExpect(status().isBadRequest());
        assertEquals(0, repositorio.contar());
    }

    @Test
    void laSaludYLasPaginasResponden() throws Exception {
        web.perform(get("/api/salud")).andExpect(status().isOk()).andExpect(jsonPath("$.estado").value("ok"));
        web.perform(get("/index.html")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Acopio Limpio SCZ")))
                .andExpect(content().string(containsString("Cancelar este pedido")));
        web.perform(get("/admin.html")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Pedidos de piloto")));
    }
}
