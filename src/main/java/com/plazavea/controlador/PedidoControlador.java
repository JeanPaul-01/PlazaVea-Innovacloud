package com.plazavea.controlador;

import com.plazavea.servicio.PedidoServicio;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Controlador MVC: recibe acciones de la vista y coordina el servicio. */
public class PedidoControlador {
    private final PedidoServicio servicio;

    public PedidoControlador(PedidoServicio servicio) {
        this.servicio = servicio;
    }

    public List<Map<String, Object>> listar() throws SQLException {
        return servicio.listarPedidos();
    }

    public Optional<Map<String, Object>> buscar(long id) throws SQLException {
        return servicio.buscarPedido(id);
    }
}
