package com.plazavea.dao;

/** DAO concreto para la entidad DetallePedido. */
public class DetallePedidoDAO extends JdbcDao {
    public DetallePedidoDAO() {
        super("detallepedido", "id_detalle", "id_pedido", "id_producto", "cantidad", "precio_unitario", "cantidad_preparada");
    }
}
