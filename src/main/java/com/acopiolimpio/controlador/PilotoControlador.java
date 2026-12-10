package com.acopiolimpio.controlador;

import com.acopiolimpio.modelo.SolicitudPiloto;
import com.acopiolimpio.repositorio.PilotoRepositorio;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Valida los pedidos de piloto, los guarda y deja verlos solo con la clave de administración.
 */
@Component
public class PilotoControlador {

    public static final List<String> ROLES = List.of("Administración", "Residente", "Personal del condominio", "Otro");

    private PilotoRepositorio repositorio;
    private String claveAdministracion;

    public PilotoControlador(PilotoRepositorio repositorio,
            @Value("${acopio.admin-clave:}") String claveAdministracion) {
        this.repositorio = repositorio;
        this.claveAdministracion = claveAdministracion;
    }

    /**
     * Revisa cada campo, limpia los espacios y guarda. Devuelve el id nuevo.
     * Si el campo trampa viene lleno (un robot), no guarda nada y devuelve 0.
     */
    public int registrar(SolicitudPiloto solicitud) {
        if (solicitud == null) {
            throw new IllegalArgumentException("Faltan los datos del formulario.");
        }
        if (solicitud.sitio() != null && !solicitud.sitio().isBlank()) {
            return 0;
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
        return repositorio.insertar(nombre, rol, condominio, viviendas, whatsapp, comentario.isEmpty() ? null : comentario);
    }

    /** La lista completa, solo si la clave coincide con ADMIN_CLAVE. */
    public ArrayList<SolicitudPiloto> listar(String clave) {
        if (!claveCorrecta(clave)) {
            throw new SecurityException("Clave incorrecta.");
        }
        return repositorio.listar();
    }

    /** Compara sin cortar a la mitad (así no se puede adivinar la clave por el tiempo de respuesta). */
    boolean claveCorrecta(String clave) {
        if (claveAdministracion == null || claveAdministracion.isBlank() || clave == null) {
            return false;
        }
        return MessageDigest.isEqual(clave.getBytes(StandardCharsets.UTF_8),
                claveAdministracion.getBytes(StandardCharsets.UTF_8));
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
