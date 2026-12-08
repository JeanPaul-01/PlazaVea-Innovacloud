
package com.plazavea.dao;

/**
 * DAO concreto para la entidad Cliente.
 */
public class ClienteDAO extends JdbcDao {

    public ClienteDAO() {
        super(
            "cliente",
            "id_cliente",
            "id_usuario",
            "telefono"
        );
    }
}
