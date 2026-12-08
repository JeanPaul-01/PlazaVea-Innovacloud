package com.plazavea.dao;

import com.plazavea.configuracion.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;

/** Implementación JDBC reutilizable del patrón DAO. */
public abstract class JdbcDao implements Dao {
    private static final Pattern IDENTIFICADOR_SQL = Pattern.compile("[a-z][a-z0-9_]*");

    private final String tabla;
    private final String clavePrimaria;
    private final Set<String> columnasPermitidas;

    protected JdbcDao(String tabla, String clavePrimaria, String... columnas) {
        this.tabla = validarIdentificador(tabla);
        this.clavePrimaria = validarIdentificador(clavePrimaria);
        Objects.requireNonNull(columnas, "Las columnas no pueden ser null.");
        if (columnas.length == 0) {
            throw new IllegalArgumentException("Debe declararse al menos una columna permitida.");
        }
        for (String columna : columnas) {
            validarIdentificador(columna);
            if (clavePrimaria.equals(columna)) {
                throw new IllegalArgumentException("La clave primaria no debe incluirse entre las columnas editables.");
            }
        }
        this.columnasPermitidas = Set.of(columnas);
    }

    @Override
    public List<Map<String, Object>> listarTodos() throws SQLException {
        String sql = "SELECT * FROM " + tabla + " ORDER BY " + clavePrimaria;
        List<Map<String, Object>> filas = new ArrayList<>();
        try (Connection cn = ConexionBD.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) filas.add(mapear(rs));
        }
        return filas;
    }

    @Override
    public Optional<Map<String, Object>> buscarPorId(long id) throws SQLException {
        if (id <= 0) throw new IllegalArgumentException("El ID debe ser mayor que cero.");
        String sql = "SELECT * FROM " + tabla + " WHERE " + clavePrimaria + " = ?";
        try (Connection cn = ConexionBD.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        }
    }

    @Override
    public long crear(Map<String, Object> datos) throws SQLException {
        validarDatos(datos);
        if (datos.isEmpty()) throw new IllegalArgumentException("No hay datos para insertar.");

        List<String> columnas = new ArrayList<>(datos.keySet());
        String nombres = String.join(", ", columnas);
        String signos = String.join(", ", Collections.nCopies(columnas.size(), "?"));
        String sql = "INSERT INTO " + tabla + " (" + nombres + ") VALUES (" + signos + ")";

        try (Connection cn = ConexionBD.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            int i = 1;
            for (String columna : columnas) ps.setObject(i++, datos.get(columna));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getLong(1);
            }
            throw new SQLException("La inserción en " + tabla + " se realizó, pero MySQL no devolvió la clave generada.");
        }
    }

    @Override
    public boolean actualizar(long id, Map<String, Object> datos) throws SQLException {
        if (id <= 0) throw new IllegalArgumentException("El ID debe ser mayor que cero.");
        validarDatos(datos);
        if (datos.isEmpty()) throw new IllegalArgumentException("No hay datos para actualizar.");

        List<String> columnas = new ArrayList<>(datos.keySet());
        String asignaciones = String.join(", ", columnas.stream().map(c -> c + " = ?").toList());
        String sql = "UPDATE " + tabla + " SET " + asignaciones + " WHERE " + clavePrimaria + " = ?";

        try (Connection cn = ConexionBD.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            int i = 1;
            for (String columna : columnas) ps.setObject(i++, datos.get(columna));
            ps.setLong(i, id);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean eliminar(long id) throws SQLException {
        if (id <= 0) throw new IllegalArgumentException("El ID debe ser mayor que cero.");
        String sql = "DELETE FROM " + tabla + " WHERE " + clavePrimaria + " = ?";
        try (Connection cn = ConexionBD.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private void validarDatos(Map<String, Object> datos) {
        Objects.requireNonNull(datos, "Los datos no pueden ser null.");
        for (String columna : datos.keySet()) {
            if (!columnasPermitidas.contains(columna)) {
                throw new IllegalArgumentException("Columna no permitida para " + tabla + ": " + columna);
            }
        }
    }

    private String validarIdentificador(String identificador) {
        Objects.requireNonNull(identificador, "El identificador SQL no puede ser null.");
        if (!IDENTIFICADOR_SQL.matcher(identificador).matches()) {
            throw new IllegalArgumentException("Identificador SQL no válido: " + identificador);
        }
        return identificador;
    }

    private Map<String, Object> mapear(ResultSet rs) throws SQLException {
        Map<String, Object> fila = new LinkedHashMap<>();
        ResultSetMetaData md = rs.getMetaData();
        for (int i = 1; i <= md.getColumnCount(); i++) {
            fila.put(md.getColumnLabel(i), rs.getObject(i));
        }
        return fila;
    }
}
