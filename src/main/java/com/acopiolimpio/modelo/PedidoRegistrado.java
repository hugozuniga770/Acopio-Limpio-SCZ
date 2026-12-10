package com.acopiolimpio.modelo;

/**
 * Lo que vuelve al guardar un pedido.
 *
 * @param id     número del pedido en la base (0 si no se guardó porque era un robot)
 * @param codigo código secreto para que la misma persona pueda cancelar su pedido
 */
public record PedidoRegistrado(int id, String codigo) {
}
