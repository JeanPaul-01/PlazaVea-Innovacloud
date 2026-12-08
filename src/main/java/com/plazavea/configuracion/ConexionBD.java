package com.plazavea.configuracion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Centraliza la creación de conexiones JDBC a MySQL. */
public final class ConexionBD {
    private static final String URL_PREDETERMINADA =
        "jdbc:mysql://localhost:3306/plazavea?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Lima";

    private ConexionBD() { }

    public static Connection obtenerConexion() throws SQLException {
        String url = System.getenv().getOrDefault("DB_URL", URL_PREDETERMINADA);
        String usuario = System.getenv().getOrDefault("DB_USER", "root");
        String clave = System.getenv("DB_PASSWORD");

        if (clave == null || clave.isBlank()) {
            throw new SQLException("Falta configurar la variable de entorno DB_PASSWORD.");
        }
        if (usuario.isBlank()) {
            throw new SQLException("La variable de entorno DB_USER no puede estar vacía.");
        }
        return DriverManager.getConnection(url, usuario, clave);
    }
}
