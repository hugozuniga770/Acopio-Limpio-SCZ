package com.acopiolimpio.modelo;

import java.time.OffsetDateTime;

/**
 * Un pedido de piloto que llega desde el formulario de la página.
 * Al guardarlo se le ponen el id y la fecha; antes de guardarlo van en null.
 *
 * @param sitio campo trampa invisible: una persona lo deja vacío, un robot lo llena
 */
public record SolicitudPiloto(
        Integer id,
        String nombre,
        String rol,
        String condominio,
        Integer viviendas,
        String whatsapp,
        String comentario,
        Boolean acepta,
        String sitio,
        OffsetDateTime creadoEn) {
}
