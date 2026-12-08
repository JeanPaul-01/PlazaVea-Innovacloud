package com.plazavea.servicio;

import com.plazavea.dao.PedidoDAO;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class PedidoServicio {
    private final PedidoDAO pedidoDAO;

    public PedidoServicio(PedidoDAO pedidoDAO) {
        this.pedidoDAO = pedidoDAO;
    }

    public List<Map<String, Object>> listarPedidos() throws SQLException {
        return pedidoDAO.listarTodos();
    }

    public Optional<Map<String, Object>> buscarPedido(long id) throws SQLException {
        if (id <= 0) throw new IllegalArgumentException("El ID debe ser mayor que cero.");
        return pedidoDAO.buscarPorId(id);
    }
}
