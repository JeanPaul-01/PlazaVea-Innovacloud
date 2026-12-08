package com.plazavea.dao;

/** DAO concreto para la entidad Usuario. */
public class UsuarioDAO extends JdbcDao {
    public UsuarioDAO() {
        super("usuario", "id_usuario", "id_rol", "nombres", "correo", "clave_hash", "activo");
    }
}
