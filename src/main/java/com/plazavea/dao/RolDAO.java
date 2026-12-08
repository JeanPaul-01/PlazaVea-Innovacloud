package com.plazavea.dao;

/** DAO concreto para la entidad Rol. */
public class RolDAO extends JdbcDao {
    public RolDAO() {
        super("rol", "id_rol", "nombre");
    }
}
