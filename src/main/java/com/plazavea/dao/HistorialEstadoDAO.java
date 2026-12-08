package com.plazavea.dao;

/** DAO concreto para la entidad HistorialEstado. */
public class HistorialEstadoDAO extends JdbcDao {
    public HistorialEstadoDAO() {
        super("historialestado", "id_historial", "id_pedido", "id_usuario", "estado", "fecha", "observacion");
    }
}
