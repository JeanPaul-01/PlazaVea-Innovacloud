package com.plazavea.dao;

/** DAO concreto para la entidad Stock. */
public class StockDAO extends JdbcDao {
    public StockDAO() {
        super("stock", "id_stock", "id_producto", "ubicacion", "cantidad_disponible");
    }
}
