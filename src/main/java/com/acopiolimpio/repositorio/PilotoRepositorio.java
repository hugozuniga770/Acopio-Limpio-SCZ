package com.acopiolimpio.repositorio;

import com.acopiolimpio.modelo.SolicitudPiloto;
import java.sql.PreparedStatement;
import java.sql.Types;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

/**
 * Habla con la tabla solicitud_piloto usando JdbcTemplate. Siempre con parámetros (?),
 * nunca pegando texto en el SQL.
 */
@Repository
public class PilotoRepositorio {

    private JdbcTemplate jdbc;

    public PilotoRepositorio(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** Guarda un pedido y devuelve el id que le dio la base. */
    public int insertar(String nombre, String rol, String condominio, Integer viviendas, String whatsapp,
            String comentario, String huellaCodigo) {
        KeyHolder llave = new GeneratedKeyHolder();
        jdbc.update(conexion -> {
            PreparedStatement sentencia = conexion.prepareStatement(
                    "INSERT INTO solicitud_piloto (nombre, rol, condominio, viviendas, whatsapp, comentario, codigo_hash) "
                            + "VALUES (?, ?, ?, ?, ?, ?, ?)",
                    new String[] {"id"});
            sentencia.setString(1, nombre);
            sentencia.setString(2, rol);
            sentencia.setString(3, condominio);
            if (viviendas == null) {
                sentencia.setNull(4, Types.INTEGER);
            } else {
                sentencia.setInt(4, viviendas);
            }
            sentencia.setString(5, whatsapp);
            sentencia.setString(6, comentario);
            sentencia.setString(7, huellaCodigo);
            return sentencia;
        }, llave);
        return llave.getKey().intValue();
    }

    /** Todos los pedidos, del más nuevo al más viejo. */
    public ArrayList<SolicitudPiloto> listar() {
        return new ArrayList<>(jdbc.query(
                "SELECT id, nombre, rol, condominio, viviendas, whatsapp, comentario, creado_en "
                        + "FROM solicitud_piloto ORDER BY id DESC",
                (fila, numero) -> new SolicitudPiloto(
                        fila.getInt("id"),
                        fila.getString("nombre"),
                        fila.getString("rol"),
                        fila.getString("condominio"),
                        (Integer) fila.getObject("viviendas"),
                        fila.getString("whatsapp"),
                        fila.getString("comentario"),
                        true,
                        null,
                        fila.getObject("creado_en", OffsetDateTime.class))));
    }

    /**
     * La huella del código para cancelar. Vacío si el pedido no existe; texto vacío si existe pero
     * no tiene código (pedidos de antes de esta versión).
     */
    public Optional<String> huellaDelCodigo(int id) {
        List<String> filas = jdbc.query("SELECT codigo_hash FROM solicitud_piloto WHERE id = ?",
                (fila, numero) -> fila.getString("codigo_hash") == null ? "" : fila.getString("codigo_hash"), id);
        return filas.isEmpty() ? Optional.empty() : Optional.of(filas.get(0));
    }

    /** Borra un pedido. Devuelve true si había una fila con ese id. */
    public boolean borrar(int id) {
        return jdbc.update("DELETE FROM solicitud_piloto WHERE id = ?", id) == 1;
    }

    public int contar() {
        Integer total = jdbc.queryForObject("SELECT COUNT(*) FROM solicitud_piloto", Integer.class);
        return total == null ? 0 : total;
    }
}
