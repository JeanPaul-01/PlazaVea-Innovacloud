package com.plazavea.presentacion;

import java.util.List;
import java.util.Map;

public class VistaConsola {
    public void mostrarTitulo() {
        System.out.println("\n=== PLAZAVEA | Gestión y seguimiento de pedidos ===");
    }

    public void mostrarPedidos(List<Map<String, Object>> pedidos) {
        if (pedidos.isEmpty()) {
            System.out.println("No hay pedidos registrados todavía.");
            return;
        }
        for (Map<String, Object> pedido : pedidos) {
            System.out.println("----------------------------------------");
            pedido.forEach((columna, valor) ->
                System.out.println(columna + ": " + valor));
        }
    }

    public void mostrarMensaje(String mensaje) {
        System.out.println(mensaje);
    }
}
