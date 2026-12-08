package com.plazavea.modelo;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Representación genérica de una fila de una entidad.
 * Las claves corresponden a los nombres de columnas del modelo físico.
 */
public record Registro(Map<String, Object> valores) {
    public Registro {
        valores = new LinkedHashMap<>(valores);
    }

    public Object obtener(String columna) {
        return valores.get(columna);
    }

    public static Registro desde(Map<String, Object> valores) {
        return new Registro(valores);
    }
}
