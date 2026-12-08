package com.plazavea.dao;

/** DAO concreto para la entidad Incidencia. */
public class IncidenciaDAO extends JdbcDao {
    public IncidenciaDAO() {
        super("incidencia", "id_incidencia", "id_pedido", "id_usuario", "tipo", "descripcion", "fecha", "estado");
    }
}
