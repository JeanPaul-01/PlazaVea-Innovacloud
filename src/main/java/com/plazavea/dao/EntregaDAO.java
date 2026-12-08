package com.plazavea.dao;

/** DAO concreto para la entidad Entrega. */
public class EntregaDAO extends JdbcDao {
    public EntregaDAO() {
        super("entrega", "id_entrega", "id_pedido", "id_transportista", "id_responsable", "fecha_programada", "fecha_resultado", "resultado", "observacion");
    }
}
