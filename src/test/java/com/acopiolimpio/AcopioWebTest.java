package com.acopiolimpio;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

/** La página y las rutas /api de punta a punta, con H2 en memoria (ACO-RF-01 a 10). */
@SpringBootTest
class AcopioWebTest {

    private static final String PEDIDO = """
            {"nombre":"Ana","rol":"Administración","condominio":"Condominio Las Palmas",
             "viviendas":120,"whatsapp":"+591 700 12345","comentario":"","acepta":true,"sitio":""}
            """;

    @Autowired
    private WebApplicationContext contexto;

    @Autowired
    private JdbcTemplate jdbc;

    private MockMvc web;

    @BeforeEach
    void preparar() {
        jdbc.update("DELETE FROM solicitud_piloto");
        web = MockMvcBuilders.webAppContextSetup(contexto).build();
    }

    @Test
    void laPaginaPrincipalCarga() throws Exception {
        web.perform(get("/index.html"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Acopio Limpio SCZ")));
    }

    @Test
    void calcularDevuelveElEscenarioDeLaPresentacion() throws Exception {
        web.perform(get("/api/calcular").param("viviendas", "100").param("participacion", "50")
                        .param("kgPorVivienda", "1.8"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.kgPorDia").value(90.0))
                .andExpect(jsonPath("$.biogasM3PorDia").value(9.0))
                .andExpect(jsonPath("$.kwhPorMes").value(548.1));
    }

    @Test
    void calcularConDatosMalosDevuelveMensaje() throws Exception {
        web.perform(get("/api/calcular").param("viviendas", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Las viviendas deben estar entre 1 y 5000."));
        web.perform(get("/api/calcular").param("viviendas", "muchas"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void pedirPilotoLoGuardaYSoloSeVeConLaClave() throws Exception {
        web.perform(post("/api/pilotos").contentType(MediaType.APPLICATION_JSON).content(PEDIDO))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.ok").value(true));

        web.perform(get("/api/pilotos")).andExpect(status().isForbidden());
        web.perform(get("/api/pilotos").header("X-Clave", "otra")).andExpect(status().isForbidden());
        web.perform(get("/api/pilotos").header("X-Clave", "clave-de-prueba"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].nombre").value("Ana"))
                .andExpect(jsonPath("$[0].whatsapp").value("+59170012345"))
                .andExpect(jsonPath("$[0].viviendas").value(120));
    }

    @Test
    void pedidoIncompletoSeRechaza() throws Exception {
        web.perform(post("/api/pilotos").contentType(MediaType.APPLICATION_JSON)
                        .content(PEDIDO.replace("\"acepta\":true", "\"acepta\":false")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Necesitamos tu permiso para escribirte por WhatsApp."));
        web.perform(post("/api/pilotos").contentType(MediaType.APPLICATION_JSON)
                        .content(PEDIDO.replace("+591 700 12345", "abc")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void unRobotQueLlenaElCampoTrampaNoSeGuarda() throws Exception {
        web.perform(post("/api/pilotos").contentType(MediaType.APPLICATION_JSON)
                        .content(PEDIDO.replace("\"sitio\":\"\"", "\"sitio\":\"spam.com\"")))
                .andExpect(status().isCreated());
        web.perform(get("/api/pilotos").header("X-Clave", "clave-de-prueba"))
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void saludResponde() throws Exception {
        web.perform(get("/api/salud")).andExpect(status().isOk()).andExpect(jsonPath("$.estado").value("ok"));
    }
}
