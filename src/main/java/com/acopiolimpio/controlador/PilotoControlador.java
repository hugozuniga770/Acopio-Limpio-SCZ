package com.acopiolimpio.controlador;

import com.acopiolimpio.modelo.PedidoRegistrado;
import com.acopiolimpio.modelo.SolicitudPiloto;
import com.acopiolimpio.repositorio.PilotoRepositorio;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.NoSuchElementException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Valida los pedidos de piloto, los guarda, deja verlos solo con la clave de administración
 * y deja borrarlos con esa clave o con el código que recibió quien hizo el pedido.
 */
@Component
public class PilotoControlador {

    public static final List<String> ROLES = List.of("Administración", "Residente", "Personal del condominio", "Otro");

    private static final SecureRandom AZAR = new SecureRandom();

    private PilotoRepositorio repositorio;
    private String claveAdministracion;

    public PilotoControlador(PilotoRepositorio repositorio,
            @Value("${acopio.admin-clave:}") String claveAdministracion) {
        this.repositorio = repositorio;
        this.claveAdministracion = claveAdministracion;
    }

    /**
     * Revisa cada campo, limpia los espacios y guarda. Devuelve el id nuevo y un código para cancelar.
     * Si el campo trampa viene lleno (un robot), no guarda nada y devuelve id 0.
     */
    public PedidoRegistrado registrar(SolicitudPiloto solicitud) {
        if (solicitud == null) {
            throw new IllegalArgumentException("Faltan los datos del formulario.");
        }
        if (solicitud.sitio() != null && !solicitud.sitio().isBlank()) {
            return new PedidoRegistrado(0, "");
        }
        String nombre = obligatorio(solicitud.nombre(), 80, "Tu nombre");
        String rol = obligatorio(solicitud.rol(), 30, "Tu rol");
        if (!ROLES.contains(rol)) {
            throw new IllegalArgumentException("Elegí un rol de la lista.");
        }
        String condominio = obligatorio(solicitud.condominio(), 120, "El condominio o edificio");
        Integer viviendas = solicitud.viviendas();
        if (viviendas != null && (viviendas < 1 || viviendas > 5000)) {
            throw new IllegalArgumentException("Las viviendas deben estar entre 1 y 5000.");
        }
        String whatsapp = limpiarWhatsapp(solicitud.whatsapp());
        String comentario = solicitud.comentario() == null ? "" : solicitud.comentario().trim();
        if (comentario.length() > 300) {
            throw new IllegalArgumentException("El comentario puede tener hasta 300 caracteres.");
        }
        if (!Boolean.TRUE.equals(solicitud.acepta())) {
            throw new IllegalArgumentException("Necesitamos tu permiso para escribirte por WhatsApp.");
        }
        String codigo = nuevoCodigo();
        int id = repositorio.insertar(nombre, rol, condominio, viviendas, whatsapp,
                comentario.isEmpty() ? null : comentario, huella(codigo));
        return new PedidoRegistrado(id, codigo);
    }

    /** La lista completa, solo si la clave coincide con ADMIN_CLAVE. */
    public ArrayList<SolicitudPiloto> listar(String clave) {
        if (!claveCorrecta(clave)) {
            throw new SecurityException("Clave incorrecta.");
        }
        return repositorio.listar();
    }

    /**
     * Borra un pedido. Lo puede hacer el equipo (con la clave) o quien lo envió (con su código).
     *
     * @throws NoSuchElementException si no existe ese pedido
     * @throws SecurityException      si la clave y el código no sirven
     */
    public void borrar(int id, String clave, String codigo) {
        String huellaGuardada = repositorio.huellaDelCodigo(id)
                .orElseThrow(() -> new NoSuchElementException("No existe ese pedido."));
        boolean conCodigo = codigo != null && !codigo.isBlank() && !huellaGuardada.isEmpty()
                && iguales(huella(codigo.trim()), huellaGuardada);
        if (!conCodigo && !claveCorrecta(clave)) {
            throw new SecurityException("Código o clave incorrectos.");
        }
        repositorio.borrar(id);
    }

    /** Compara sin cortar a la mitad (así no se puede adivinar la clave por el tiempo de respuesta). */
    boolean claveCorrecta(String clave) {
        if (claveAdministracion == null || claveAdministracion.isBlank() || clave == null) {
            return false;
        }
        return iguales(clave, claveAdministracion);
    }

    /** 32 caracteres al azar (128 bits): imposible de adivinar. */
    static String nuevoCodigo() {
        byte[] bytes = new byte[16];
        AZAR.nextBytes(bytes);
        return HexFormat.of().formatHex(bytes);
    }

    /** En la base se guarda la huella SHA-256 del código, nunca el código. */
    static String huella(String codigo) {
        try {
            byte[] resumen = MessageDigest.getInstance("SHA-256").digest(codigo.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(resumen);
        } catch (NoSuchAlgorithmException error) {
            throw new IllegalStateException("Java sin SHA-256", error);
        }
    }

    private static boolean iguales(String a, String b) {
        return MessageDigest.isEqual(a.getBytes(StandardCharsets.UTF_8), b.getBytes(StandardCharsets.UTF_8));
    }

    private static String obligatorio(String valor, int maximo, String campo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException(campo + " es obligatorio.");
        }
        String limpio = valor.trim();
        if (limpio.length() > maximo) {
            throw new IllegalArgumentException(campo + " puede tener hasta " + maximo + " caracteres.");
        }
        return limpio;
    }

    /** Deja solo dígitos (y un + al inicio). Acepta números de 7 a 15 dígitos, como +591 7xxxxxxx. */
    static String limpiarWhatsapp(String valor) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException("Tu WhatsApp es obligatorio.");
        }
        String texto = valor.trim();
        String digitos = texto.replaceAll("[^0-9]", "");
        if (digitos.length() < 7 || digitos.length() > 15 || !texto.matches("[+0-9 ()-]+")) {
            throw new IllegalArgumentException("Revisá tu número de WhatsApp (solo números, por ejemplo 70012345).");
        }
        return texto.startsWith("+") ? "+" + digitos : digitos;
    }
}
