package com.plazavea.dao;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface Dao {
    List<Map<String, Object>> listarTodos() throws SQLException;
    Optional<Map<String, Object>> buscarPorId(long id) throws SQLException;
    long crear(Map<String, Object> datos) throws SQLException;
    boolean actualizar(long id, Map<String, Object> datos) throws SQLException;
    boolean eliminar(long id) throws SQLException;
}
