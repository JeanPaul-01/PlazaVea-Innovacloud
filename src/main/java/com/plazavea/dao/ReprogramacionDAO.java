package com.plazavea.dao;

/** DAO concreto para la entidad Reprogramacion. */
public class ReprogramacionDAO extends JdbcDao {
    public ReprogramacionDAO() {
        super("reprogramacion", "id_reprogramacion", "id_entrega", "id_usuario", "fecha_registro", "fecha_anterior", "fecha_nueva", "motivo");
    }
}
