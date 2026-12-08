package com.plazavea.dao;

/** DAO concreto para la entidad Preparacion. */
public class PreparacionDAO extends JdbcDao {
    public PreparacionDAO() {
        super("preparacion", "id_preparacion", "id_pedido", "id_usuario", "fecha_inicio", "fecha_fin");
    }
}
