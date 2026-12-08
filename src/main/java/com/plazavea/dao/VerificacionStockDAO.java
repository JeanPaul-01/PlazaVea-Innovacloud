package com.plazavea.dao;

/** DAO concreto para la entidad VerificacionStock. */
public class VerificacionStockDAO extends JdbcDao {
    public VerificacionStockDAO() {
        super("verificacionstock", "id_verificacion", "id_detalle", "id_stock", "id_usuario", "fecha", "cantidad_disponible", "resultado");
    }
}
