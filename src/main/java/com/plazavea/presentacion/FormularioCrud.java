package com.plazavea.presentacion;

import com.plazavea.configuracion.ConexionBD;
import com.plazavea.dao.Dao;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.*;
import java.util.*;
import java.util.List;

/** Construye formularios CRUD a partir del esquema real de MySQL. */
final class FormularioCrud {
    private FormularioCrud() {}

    static boolean crear(Component parent, String tabla, Dao dao) throws Exception {
        Map<String, Object> datos = mostrarFormulario(parent, tabla, null);
        if (datos == null) return false;
        dao.crear(datos);
        return true;
    }

    static boolean actualizar(Component parent, String tabla, Dao dao, Map<String, Object> actual) throws Exception {
        Object id = actual.get(clavePrimaria(tabla));
        if (id == null) throw new IllegalArgumentException("No se pudo identificar el registro seleccionado.");
        Map<String, Object> datos = mostrarFormulario(parent, tabla, actual);
        if (datos == null) return false;
        return dao.actualizar(Long.parseLong(id.toString()), datos);
    }

    private static Map<String, Object> mostrarFormulario(Component parent, String tabla,
                                                          Map<String, Object> actual) throws Exception {
        List<Columna> columnas = obtenerColumnas(tabla);
        Map<String, JComboBox<OpcionFK>> relaciones = obtenerRelaciones(tabla);
        JPanel campos = new JPanel(new GridBagLayout());
        campos.setBorder(new EmptyBorder(8, 8, 8, 8));
        Map<String, JComponent> controles = new LinkedHashMap<>();
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 5, 5, 5);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 0;
        int fila = 0;
        for (Columna col : columnas) {
            if (col.autoincremental || (actual == null && col.defecto != null)) continue;
            c.gridx = 0; c.gridy = fila; c.weightx = 0;
            campos.add(new JLabel(etiqueta(col.nombre) + (col.nullable ? " (opcional)" : "")), c);
            JComponent control;
            Object valor = actual == null ? null : actual.get(col.nombre);
            JComboBox<OpcionFK> fk = relaciones.get(col.nombre);
            if (fk != null) {
                control = fk;
                if (col.nullable) fk.insertItemAt(new OpcionFK(null, "— Sin asignar —"), 0);
                if (fk.getItemCount() == 0) fk.addItem(new OpcionFK(null, "No hay registros relacionados"));
                seleccionarFK(fk, valor);
            } else if (esBooleano(col.tipo)) {
                JCheckBox check = new JCheckBox("Activo");
                check.setSelected(valor == null ? Boolean.TRUE.equals(col.defecto) || "1".equals(String.valueOf(col.defecto)) : Boolean.parseBoolean(valor.toString()) || "1".equals(valor.toString()));
                control = check;
            } else {
                JTextField texto = new JTextField(22);
                texto.setText(valor == null ? valorInicial(tabla, col.nombre) : valor.toString());
                if (col.tipo.equalsIgnoreCase("text") || col.tamano > 180) texto.setColumns(28);
                control = texto;
            }
            c.gridx = 1; c.weightx = 1;
            campos.add(control, c);
            controles.put(col.nombre, control);
            fila++;
        }
        JScrollPane scroll = new JScrollPane(campos);
        scroll.setPreferredSize(new Dimension(570, Math.min(520, Math.max(180, fila * 43 + 25))));
        int opcion = JOptionPane.showConfirmDialog(parent, scroll,
            (actual == null ? "Registrar " : "Editar ") + tabla,
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (opcion != JOptionPane.OK_OPTION) return null;
        Map<String, Object> resultado = new LinkedHashMap<>();
        for (Columna col : columnas) {
            JComponent control = controles.get(col.nombre);
            if (control == null) continue;
            Object valor;
            if (control instanceof JComboBox<?> combo) {
                OpcionFK seleccionado = (OpcionFK) combo.getSelectedItem();
                valor = seleccionado == null ? null : seleccionado.id;
            } else if (control instanceof JCheckBox check) {
                valor = check.isSelected();
            } else {
                String texto = ((JTextField) control).getText().trim();
                if (texto.isEmpty()) {
                    if (!col.nullable) throw new IllegalArgumentException("El campo " + col.nombre + " es obligatorio.");
                    valor = null;
                } else valor = convertir(texto, col.tipo, col.nombre);
            }
            if (valor == null && !col.nullable && !(control instanceof JComboBox<?>))
                throw new IllegalArgumentException("El campo " + col.nombre + " es obligatorio.");
            resultado.put(col.nombre, valor);
        }
        return resultado;
    }

    private static Object convertir(String texto, String tipo, String campo) {
        try {
            String t = tipo.toLowerCase(Locale.ROOT);
            if (t.contains("int") || t.equals("bigint") || t.equals("smallint")) return Long.valueOf(texto);
            if (t.contains("decimal") || t.contains("numeric") || t.contains("double") || t.contains("float")) return new BigDecimal(texto.replace(',', '.'));
            if (t.equals("date")) return java.sql.Date.valueOf(texto);
            if (t.startsWith("datetime") || t.equals("timestamp")) return Timestamp.valueOf(texto.replace('T', ' '));
            if (t.equals("time")) return Time.valueOf(texto);
            if (t.equals("tinyint") && (texto.equals("0") || texto.equals("1"))) return Integer.valueOf(texto);
            return texto;
        } catch (Exception ex) {
            throw new IllegalArgumentException("Valor inválido para " + campo + ". Revisa el formato y el tipo de dato.");
        }
    }

    private static String valorInicial(String tabla, String columna) {
        if (tabla.equals("pedido") && columna.equals("codigo")) return "PV-" + java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        if (tabla.equals("preparacion") && columna.equals("fecha_inicio")) return java.time.LocalDateTime.now().withNano(0).toString().replace('T', ' ');
        if (tabla.equals("entrega") && columna.equals("fecha_programada")) return java.time.LocalDateTime.now().plusDays(1).withNano(0).toString().replace('T', ' ');
        if (tabla.equals("reprogramacion") && columna.equals("fecha_anterior")) return java.time.LocalDateTime.now().plusDays(1).withNano(0).toString().replace('T', ' ');
        if (tabla.equals("reprogramacion") && columna.equals("fecha_nueva")) return java.time.LocalDateTime.now().plusDays(2).withNano(0).toString().replace('T', ' ');
        if (columna.equals("fecha")) return java.time.LocalDateTime.now().withNano(0).toString().replace('T', ' ');
        if (columna.equals("resultado") && tabla.equals("entrega")) return "PENDIENTE";
        if (columna.equals("estado") && tabla.equals("incidencia")) return "ABIERTA";
        if (columna.equals("activo")) return "1";
        return "";
    }

    private static List<Columna> obtenerColumnas(String tabla) throws SQLException {
        List<Columna> lista = new ArrayList<>();
        try (Connection cn = ConexionBD.obtenerConexion(); ResultSet rs = cn.getMetaData().getColumns(cn.getCatalog(), null, tabla, "%")) {
            while (rs.next()) lista.add(new Columna(rs.getString("COLUMN_NAME"), rs.getString("TYPE_NAME"),
                rs.getInt("COLUMN_SIZE"), rs.getInt("NULLABLE") == DatabaseMetaData.columnNullable,
                rs.getString("COLUMN_DEF"), "YES".equalsIgnoreCase(rs.getString("IS_AUTOINCREMENT"))));
        }
        if (lista.isEmpty()) throw new SQLException("No se encontraron columnas para la tabla " + tabla + ".");
        return lista;
    }

    private static Map<String, JComboBox<OpcionFK>> obtenerRelaciones(String tabla) throws SQLException {
        Map<String, JComboBox<OpcionFK>> resultado = new HashMap<>();
        try (Connection cn = ConexionBD.obtenerConexion(); ResultSet rs = cn.getMetaData().getImportedKeys(cn.getCatalog(), null, tabla)) {
            while (rs.next()) {
                String columna = rs.getString("FKCOLUMN_NAME");
                String tablaRef = rs.getString("PKTABLE_NAME");
                String pk = rs.getString("PKCOLUMN_NAME");
                JComboBox<OpcionFK> combo = new JComboBox<>();
                String pkRef = clavePrimaria(tablaRef);
                String etiqueta = columnaEtiqueta(tablaRef, pkRef);
                String sql = "SELECT " + pk + ", " + etiqueta + " FROM " + tablaRef + " ORDER BY " + pk;
                try (PreparedStatement ps = cn.prepareStatement(sql); ResultSet datos = ps.executeQuery()) {
                    while (datos.next()) combo.addItem(new OpcionFK(datos.getObject(1), datos.getObject(1) + " - " + datos.getString(2)));
                }
                resultado.put(columna, combo);
            }
        }
        return resultado;
    }

    private static String columnaEtiqueta(String tabla, String pk) throws SQLException {
        try (Connection cn = ConexionBD.obtenerConexion(); ResultSet rs = cn.getMetaData().getColumns(cn.getCatalog(), null, tabla, "%")) {
            while (rs.next()) {
                String nombre = rs.getString("COLUMN_NAME");
                if (!nombre.equals(pk) && !nombre.startsWith("id_") && !nombre.equals("clave_hash")) return nombre;
            }
        }
        return pk;
    }

    private static void seleccionarFK(JComboBox<OpcionFK> combo, Object valor) {
        if (valor == null) { if (combo.getItemCount() > 0) combo.setSelectedIndex(0); return; }
        for (int i = 0; i < combo.getItemCount(); i++) if (Objects.equals(String.valueOf(combo.getItemAt(i).id), String.valueOf(valor))) { combo.setSelectedIndex(i); return; }
    }

    private static String clavePrimaria(String tabla) {
        return switch (tabla) {
            case "rol" -> "id_rol"; case "usuario" -> "id_usuario"; case "cliente" -> "id_cliente";
            case "producto" -> "id_producto"; case "pedido" -> "id_pedido"; case "detallepedido" -> "id_detalle";
            case "stock" -> "id_stock"; case "verificacionstock" -> "id_verificacion"; case "historialestado" -> "id_historial";
            case "preparacion" -> "id_preparacion"; case "entrega" -> "id_entrega"; case "reprogramacion" -> "id_reprogramacion";
            case "incidencia" -> "id_incidencia"; default -> throw new IllegalArgumentException("Tabla no admitida: " + tabla);
        };
    }
    private static boolean esBooleano(String tipo) { return tipo.equalsIgnoreCase("tinyint") || tipo.equalsIgnoreCase("boolean") || tipo.equalsIgnoreCase("bit"); }
    private static String etiqueta(String nombre) { return nombre.replace('_', ' '); }

    private record Columna(String nombre, String tipo, int tamano, boolean nullable, String defecto, boolean autoincremental) {}
    private static final class OpcionFK {
        final Object id; final String texto;
        OpcionFK(Object id, String texto) { this.id = id; this.texto = texto; }
        @Override public String toString() { return texto; }
    }
}
