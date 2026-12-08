
package com.plazavea.dao;

/**
 * DAO concreto para la entidad Pedido.
 */
public class PedidoDAO extends JdbcDao {

    public PedidoDAO() {
        super(
            "pedido",
            "id_pedido",
            "codigo",
            "id_cliente",
            "canal",
            "modalidad",
            "direccion_entrega",
            "tienda_recojo"
        );
    }
}
