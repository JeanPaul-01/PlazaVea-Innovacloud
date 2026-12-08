package com.plazavea.dao;

/** DAO concreto para la entidad Producto. */
public class ProductoDAO extends JdbcDao {
    public ProductoDAO() {
        super("producto", "id_producto", "sku", "nombre", "precio", "activo");
    }
}
