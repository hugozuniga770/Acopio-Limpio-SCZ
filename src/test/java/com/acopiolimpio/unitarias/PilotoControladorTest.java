package com.acopiolimpio.unitarias;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.acopiolimpio.controlador.PilotoControlador;
import com.acopiolimpio.modelo.PedidoRegistrado;
import com.acopiolimpio.modelo.SolicitudPiloto;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

/** Unitarias: validaciones, clave y borrado de pedidos, con un repositorio en memoria (ACO-RF-05 a 08, 11). */
@Tag("unitaria")
class PilotoControladorTest {

    private static final String CLAVE = "clave-del-equipo";

    private RepositorioFalso repositorio;
    private PilotoControlador pilotos;

    @BeforeEach
    void preparar() {
        repositorio = new RepositorioFalso();
        pilotos = new PilotoControlador(repositorio, CLAVE);
    }

    /** Un pedido válido; cada prueba cambia solo lo que le interesa. */
    private static SolicitudPiloto pedido(String nombre, String rol, String condominio, Integer viviendas,
            String whatsapp, String comentario, Boolean acepta, String sitio) {
        return new SolicitudPiloto(null, nombre, rol, condominio, viviendas, whatsapp, comentario, acepta, sitio, null);
    }

    private static SolicitudPiloto valido() {
        return pedido("Ana", "Administración", "Condominio Las Palmas", 120, "70012345", "", true, "");
    }

    private static void rechaza(Executable accion, String mensaje) {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class, accion);
        assertEquals(mensaje, error.getMessage());
    }

    @Test
    void pedidoValidoSeGuardaYDevuelveId() {
        PedidoRegistrado r = pilotos.registrar(valido());
        assertEquals(1, r.id());
        assertEquals(1, repositorio.contar());
    }

    @Test
    void limpiaLosEspaciosDeLosTextos() {
        pilotos.registrar(pedido("  Ana  ", "Residente", "  Torre Norte ", null, " 70012345 ", "  hola  ", true, null));
        SolicitudPiloto guardada = repositorio.ultima();
        assertEquals("Ana", guardada.nombre());
        assertEquals("Torre Norte", guardada.condominio());
        assertEquals("hola", guardada.comentario());
    }

    @Test
    void elNombreEsObligatorio() {
        rechaza(() -> pilotos.registrar(pedido("  ", "Residente", "X", null, "70012345", "", true, "")),
                "Tu nombre es obligatorio.");
    }

    @Test
    void elNombreTieneComoMaximo80Caracteres() {
        rechaza(() -> pilotos.registrar(pedido("a".repeat(81), "Residente", "X", null, "70012345", "", true, "")),
                "Tu nombre puede tener hasta 80 caracteres.");
    }

    @Test
    void elRolDebeSerDeLaLista() {
        rechaza(() -> pilotos.registrar(pedido("Ana", "Alcalde", "X", null, "70012345", "", true, "")),
                "Elegí un rol de la lista.");
    }

    @Test
    void aceptaLosCuatroRoles() {
        for (String rol : PilotoControlador.ROLES) {
            pilotos.registrar(pedido("Ana", rol, "X", null, "70012345", "", true, ""));
        }
        assertEquals(4, repositorio.contar());
    }

    @Test
    void elCondominioEsObligatorio() {
        rechaza(() -> pilotos.registrar(pedido("Ana", "Residente", null, null, "70012345", "", true, "")),
                "El condominio o edificio es obligatorio.");
    }

    @Test
    void lasViviendasSonOpcionales() {
        pilotos.registrar(pedido("Ana", "Residente", "X", null, "70012345", null, true, null));
        assertNull(repositorio.ultima().viviendas());
    }

    @Test
    void rechazaViviendasFueraDeRango() {
        rechaza(() -> pilotos.registrar(pedido("Ana", "Residente", "X", 0, "70012345", "", true, "")),
                "Las viviendas deben estar entre 1 y 5000.");
        rechaza(() -> pilotos.registrar(pedido("Ana", "Residente", "X", 5001, "70012345", "", true, "")),
                "Las viviendas deben estar entre 1 y 5000.");
    }

    @Test
    void elComentarioTieneComoMaximo300Caracteres() {
        rechaza(() -> pilotos.registrar(pedido("Ana", "Residente", "X", null, "70012345", "x".repeat(301), true, "")),
                "El comentario puede tener hasta 300 caracteres.");
    }

    @Test
    void unComentarioVacioSeGuardaComoNulo() {
        pilotos.registrar(pedido("Ana", "Residente", "X", null, "70012345", "   ", true, ""));
        assertNull(repositorio.ultima().comentario());
    }

    @Test
    void sinPermisoNoSeGuarda() {
        String mensaje = "Necesitamos tu permiso para escribirte por WhatsApp.";
        rechaza(() -> pilotos.registrar(pedido("Ana", "Residente", "X", null, "70012345", "", false, "")), mensaje);
        rechaza(() -> pilotos.registrar(pedido("Ana", "Residente", "X", null, "70012345", "", null, "")), mensaje);
        assertEquals(0, repositorio.contar());
    }

    @Test
    void unRobotQueLlenaElCampoTrampaNoSeGuarda() {
        PedidoRegistrado r = pilotos.registrar(pedido("Bot", "Otro", "X", null, "70012345", "", true, "spam.com"));
        assertEquals(0, r.id());
        assertEquals(0, repositorio.llamadasInsertar);
    }

    @Test
    void unPedidoNuloSeRechaza() {
        rechaza(() -> pilotos.registrar(null), "Faltan los datos del formulario.");
    }

    @Test
    void elWhatsappQuedaSoloConNumeros() {
        pilotos.registrar(pedido("Ana", "Residente", "X", null, "(700) 12-345", "", true, ""));
        assertEquals("70012345", repositorio.ultima().whatsapp());
    }

    @Test
    void elWhatsappConservaElMasDelPais() {
        pilotos.registrar(pedido("Ana", "Residente", "X", null, "+591 700 12345", "", true, ""));
        assertEquals("+59170012345", repositorio.ultima().whatsapp());
    }

    @Test
    void elWhatsappNoAceptaLetras() {
        rechaza(() -> pilotos.registrar(pedido("Ana", "Residente", "X", null, "7001234a", "", true, "")),
                "Revisá tu número de WhatsApp (solo números, por ejemplo 70012345).");
    }

    @Test
    void elWhatsappDebeTenerEntre7Y15Digitos() {
        String mensaje = "Revisá tu número de WhatsApp (solo números, por ejemplo 70012345).";
        rechaza(() -> pilotos.registrar(pedido("Ana", "Residente", "X", null, "700123", "", true, "")), mensaje);
        rechaza(() -> pilotos.registrar(pedido("Ana", "Residente", "X", null, "1234567890123456", "", true, "")), mensaje);
    }

    @Test
    void elWhatsappEsObligatorio() {
        rechaza(() -> pilotos.registrar(pedido("Ana", "Residente", "X", null, " ", "", true, "")),
                "Tu WhatsApp es obligatorio.");
    }

    @Test
    void conLaClaveCorrectaSeVeLaLista() {
        pilotos.registrar(valido());
        pilotos.registrar(pedido("Luis", "Residente", "Torre", null, "70012346", "", true, ""));
        assertEquals("Luis", pilotos.listar(CLAVE).get(0).nombre());
        assertEquals(2, pilotos.listar(CLAVE).size());
    }

    @Test
    void conClaveIncorrectaOSinClaveNoSeVeNada() {
        assertThrows(SecurityException.class, () -> pilotos.listar("otra"));
        assertThrows(SecurityException.class, () -> pilotos.listar(null));
    }

    @Test
    void siNoHayClaveConfiguradaNadiePuedeVerLaLista() {
        PilotoControlador sinClave = new PilotoControlador(repositorio, "");
        assertThrows(SecurityException.class, () -> sinClave.listar(""));
    }

    @Test
    void cadaPedidoRecibeUnCodigoDistintoYLargo() {
        String uno = pilotos.registrar(valido()).codigo();
        String dos = pilotos.registrar(valido()).codigo();
        assertEquals(32, uno.length());
        assertNotEquals(uno, dos);
        assertFalse(repositorio.huellas.containsValue(uno), "en la base va la huella, no el código");
    }

    @Test
    void quienHizoElPedidoLoPuedeCancelarConSuCodigo() {
        PedidoRegistrado r = pilotos.registrar(valido());
        pilotos.borrar(r.id(), null, r.codigo());
        assertEquals(0, repositorio.contar());
    }

    @Test
    void conOtroCodigoNoSePuedeBorrar() {
        PedidoRegistrado r = pilotos.registrar(valido());
        PedidoRegistrado otro = pilotos.registrar(valido());
        assertThrows(SecurityException.class, () -> pilotos.borrar(r.id(), null, otro.codigo()));
        assertThrows(SecurityException.class, () -> pilotos.borrar(r.id(), "mala", null));
        assertEquals(2, repositorio.contar());
    }

    @Test
    void elEquipoBorraConLaClaveYUnPedidoQueNoExisteAvisa() {
        PedidoRegistrado r = pilotos.registrar(valido());
        pilotos.borrar(r.id(), CLAVE, null);
        assertTrue(repositorio.filas.isEmpty());
        NoSuchElementException error = assertThrows(NoSuchElementException.class, () -> pilotos.borrar(r.id(), CLAVE, null));
        assertEquals("No existe ese pedido.", error.getMessage());
    }
}
