package com.plazavea.presentacion;

import com.plazavea.dao.*;
import com.plazavea.configuracion.ConexionBD;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.function.Supplier;

/** Interfaz de escritorio Swing para la gestión y consulta de pedidos. */
public class VistaEscritorio extends JFrame {
    private static final Color ROJO = new Color(190, 24, 45);
    private static final Color ROJO_OSCURO = new Color(145, 15, 34);
    private static final Color FONDO = new Color(255, 239, 220); // Naranja pastel
    private static final Color SUPERFICIE = new Color(255, 250, 244);
    private static final Color NARANJA_SUAVE = new Color(255, 226, 194);
    private static final Color TEXTO = new Color(38, 43, 51);
    private static final Color GRIS = new Color(111, 119, 130);
    private static final Color BORDE = new Color(229, 232, 237);
    private final JLabel estadoConexion = new JLabel("Verificando conexión a MySQL...");
    private final JPanel contenido = new JPanel(new CardLayout());
    private final JPanel menu = new JPanel();
    private final Map<String, JButton> botonesMenu = new LinkedHashMap<>();

    public VistaEscritorio() {
        super("PlazaVea | Gestión de pedidos");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1120, 700));
        setSize(1380, 850);
        setLocationRelativeTo(null);
        getContentPane().setBackground(FONDO);
        setLayout(new BorderLayout());
        add(crearBarraSuperior(), BorderLayout.NORTH);
        add(crearMenuLateral(), BorderLayout.WEST);
        contenido.setBackground(FONDO);
        contenido.add(crearInicio(), "Inicio");
        add(contenido, BorderLayout.CENTER);
        add(crearPie(), BorderLayout.SOUTH);
        crearModulos();
        seleccionarModulo("Inicio");
        verificarConexion();
    }

    private JPanel crearBarraSuperior() {
        JPanel barra = new JPanel(new BorderLayout());
        barra.setBackground(Color.WHITE);
        barra.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDE));
        JPanel marca = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        marca.setBorder(new EmptyBorder(15, 24, 14, 20));
        marca.setBackground(Color.WHITE);
        JLabel logo = new JLabel("PlazaVea");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 25));
        logo.setForeground(ROJO);
        JLabel separador = new JLabel("  /  ");
        separador.setForeground(new Color(190, 194, 201));
        JLabel nombre = new JLabel("Gestión de pedidos");
        nombre.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        nombre.setForeground(GRIS);
        marca.add(logo);
        marca.add(separador);
        marca.add(nombre);

        JPanel derecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        derecha.setBorder(new EmptyBorder(17, 10, 14, 22));
        derecha.setBackground(Color.WHITE);
        JLabel usuario = new JLabel("●  Panel administrativo");
        usuario.setForeground(GRIS);
        usuario.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        JButton actualizar = botonSecundario("Actualizar conexión");
        actualizar.addActionListener(e -> verificarConexion());
        derecha.add(usuario);
        derecha.add(actualizar);
        barra.add(marca, BorderLayout.WEST);
        barra.add(derecha, BorderLayout.EAST);
        return barra;
    }

    private JPanel crearMenuLateral() {
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setBackground(new Color(30, 30, 30));
        menu.setPreferredSize(new Dimension(225, 10));
        menu.setBorder(new EmptyBorder(18, 12, 18, 12));
        JLabel seccion = new JLabel("MENÚ PRINCIPAL");
        seccion.setForeground(new Color(160, 165, 174));
        seccion.setFont(new Font("Segoe UI", Font.BOLD, 10));
        seccion.setBorder(new EmptyBorder(2, 12, 12, 0));
        seccion.setAlignmentX(Component.LEFT_ALIGNMENT);
        menu.add(seccion);
        agregarBotonMenu("Inicio", "⌂");
        menu.add(Box.createVerticalStrut(5));
        JLabel operaciones = new JLabel("OPERACIONES");
        estiloEtiquetaMenu(operaciones);
        menu.add(operaciones);
        agregarBotonMenu("Pedidos", "▤");
        agregarBotonMenu("Clientes", "♙");
        agregarBotonMenu("Productos", "▣");
        agregarBotonMenu("Inventario", "▦");
        agregarBotonMenu("Detalle de pedidos", "☷");
        agregarBotonMenu("Verificación de stock", "✓");
        agregarBotonMenu("Preparación", "▧");
        agregarBotonMenu("Entregas", "➜");
        agregarBotonMenu("Reprogramaciones", "◷");
        agregarBotonMenu("Incidencias", "⚑");
        agregarBotonMenu("Historial de estados", "◴");
        menu.add(Box.createVerticalStrut(8));
        JLabel administracion = new JLabel("ADMINISTRACIÓN");
        estiloEtiquetaMenu(administracion);
        menu.add(administracion);
        agregarBotonMenu("Usuarios", "♟");
        agregarBotonMenu("Roles", "⚙");
        menu.add(Box.createVerticalGlue());
        JLabel pie = new JLabel("INNOVACLOUD  ·  PROTOTIPO");
        pie.setForeground(new Color(130, 136, 146));
        pie.setFont(new Font("Segoe UI", Font.BOLD, 9));
        pie.setBorder(new EmptyBorder(12, 10, 0, 0));
        pie.setAlignmentX(Component.LEFT_ALIGNMENT);
        menu.add(pie);
        return menu;
    }

    private void estiloEtiquetaMenu(JLabel label) {
        label.setForeground(new Color(160, 165, 174));
        label.setFont(new Font("Segoe UI", Font.BOLD, 10));
        label.setBorder(new EmptyBorder(12, 12, 9, 0));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    private void agregarBotonMenu(String nombre, String icono) {
        JButton boton = new JButton(icono + "   " + nombre);
        boton.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        boton.setOpaque(true);
        boton.setContentAreaFilled(true);
        boton.setBorderPainted(false);
        boton.setHorizontalAlignment(SwingConstants.LEFT);
        boton.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        boton.setForeground(new Color(220, 223, 229));
        boton.setBackground(new Color(30, 30, 30));
        boton.setBorder(new EmptyBorder(10, 12, 10, 8));
        boton.setFocusPainted(false);
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        boton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 39));
        boton.setAlignmentX(Component.LEFT_ALIGNMENT);
        boton.addActionListener(e -> seleccionarModulo(nombre));
        botonesMenu.put(nombre, boton);
        menu.add(boton);
    }

    private JPanel crearInicio() {
        JPanel pagina = new JPanel(new BorderLayout(0, 20));
        pagina.setBackground(FONDO);
        pagina.setBorder(new EmptyBorder(28, 32, 28, 32));
        JPanel encabezado = new JPanel();
        encabezado.setOpaque(false);
        encabezado.setLayout(new BoxLayout(encabezado, BoxLayout.Y_AXIS));
        JLabel titulo = new JLabel("Panel de control");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 25));
        titulo.setForeground(TEXTO);
        JLabel subtitulo = new JLabel("Bienvenido al sistema de gestión y seguimiento de pedidos digitales.");
        subtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitulo.setForeground(GRIS);
        encabezado.add(titulo);
        encabezado.add(Box.createVerticalStrut(6));
        encabezado.add(subtitulo);

        JPanel centro = new JPanel(new BorderLayout(0, 18));
        centro.setOpaque(false);
        JPanel tarjetas = new JPanel(new GridLayout(1, 3, 15, 0));
        tarjetas.setOpaque(false);
        tarjetas.add(tarjetaResumen("PEDIDOS", "Gestión y seguimiento", "▤", ROJO));
        tarjetas.add(tarjetaResumen("CLIENTES", "Información de clientes", "♙", new Color(45, 112, 190)));
        tarjetas.add(tarjetaResumen("OPERACIONES", "Preparación y entregas", "➜", new Color(35, 145, 105)));
        centro.add(tarjetas, BorderLayout.NORTH);

        JPanel bienvenida = new JPanel(new BorderLayout(18, 10));
        bienvenida.setBackground(SUPERFICIE);
        bienvenida.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDE), new EmptyBorder(24, 26, 24, 26)));
        JPanel texto = new JPanel();
        texto.setOpaque(false);
        texto.setLayout(new BoxLayout(texto, BoxLayout.Y_AXIS));
        JLabel tituloBloque = new JLabel("Administración de pedidos digitales");
        tituloBloque.setFont(new Font("Segoe UI", Font.BOLD, 18));
        tituloBloque.setForeground(TEXTO);
        JLabel detalle = new JLabel("Consulta la información registrada o crea un nuevo pedido desde el módulo correspondiente.");
        detalle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        detalle.setForeground(GRIS);
        texto.add(tituloBloque);
        texto.add(Box.createVerticalStrut(9));
        texto.add(detalle);
        JButton irPedidos = botonPrimario("Abrir módulo de pedidos");
        irPedidos.addActionListener(e -> seleccionarModulo("Pedidos"));
        bienvenida.add(texto, BorderLayout.CENTER);
        bienvenida.add(irPedidos, BorderLayout.EAST);
        centro.add(bienvenida, BorderLayout.CENTER);
        pagina.add(encabezado, BorderLayout.NORTH);
        pagina.add(centro, BorderLayout.CENTER);
        return pagina;
    }

    private JPanel tarjetaResumen(String titulo, String descripcion, String icono, Color color) {
        JPanel tarjeta = new JPanel(new BorderLayout(10, 10));
        tarjeta.setBackground(SUPERFICIE);
        tarjeta.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDE), new EmptyBorder(18, 18, 18, 18)));
        JLabel simbolo = new JLabel(icono);
        simbolo.setOpaque(true);
        simbolo.setBackground(new Color(color.getRed(), color.getGreen(), color.getBlue(), 22));
        simbolo.setForeground(color);
        simbolo.setFont(new Font("Segoe UI Symbol", Font.BOLD, 23));
        simbolo.setHorizontalAlignment(SwingConstants.CENTER);
        simbolo.setPreferredSize(new Dimension(48, 48));
        JLabel nombre = new JLabel(titulo);
        nombre.setFont(new Font("Segoe UI", Font.BOLD, 12));
        nombre.setForeground(TEXTO);
        JLabel desc = new JLabel(descripcion);
        desc.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        desc.setForeground(GRIS);
        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        textos.add(nombre);
        textos.add(Box.createVerticalStrut(6));
        textos.add(desc);
        tarjeta.add(simbolo, BorderLayout.WEST);
        tarjeta.add(textos, BorderLayout.CENTER);
        return tarjeta;
    }

    private void seleccionarModulo(String nombre) {
        ((CardLayout) contenido.getLayout()).show(contenido, nombre);
        botonesMenu.forEach((clave, boton) -> {
            boolean activo = clave.equals(nombre);
            boton.setBackground(activo ? ROJO : new Color(30, 30, 30));
            boton.setForeground(activo ? Color.WHITE : new Color(220, 223, 229));
            boton.setFont(new Font("Segoe UI", activo ? Font.BOLD : Font.PLAIN, 12));
        });
    }

    private JPanel crearPie() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BORDE));
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, BORDE), new EmptyBorder(9, 18, 9, 18)));
        estadoConexion.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        estadoConexion.setForeground(GRIS);
        panel.add(estadoConexion, BorderLayout.WEST);
        JLabel version = new JLabel("PlazaVea  |  Sistema académico");
        version.setForeground(GRIS);
        version.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        panel.add(version, BorderLayout.EAST);
        return panel;
    }

    private void crearModulos() {
        agregarModulo("Pedidos", "Consulta y registra los pedidos realizados por canales digitales.", PedidoDAO::new);
        agregarModulo("Clientes", "Consulta los clientes registrados.", ClienteDAO::new);
        agregarModulo("Productos", "Consulta el catálogo de productos.", ProductoDAO::new);
        agregarModulo("Inventario", "Consulta las existencias por producto y ubicación.", StockDAO::new);
        agregarModulo("Detalle de pedidos", "Consulta los productos asociados a cada pedido.", DetallePedidoDAO::new);
        agregarModulo("Verificación de stock", "Consulta el historial de verificaciones de disponibilidad.", VerificacionStockDAO::new);
        agregarModulo("Preparación", "Consulta los procesos de picking registrados.", PreparacionDAO::new);
        agregarModulo("Entregas", "Consulta las entregas y recojos programados.", EntregaDAO::new);
        agregarModulo("Reprogramaciones", "Consulta los cambios de fecha de entrega.", ReprogramacionDAO::new);
        agregarModulo("Incidencias", "Consulta las incidencias asociadas a pedidos.", IncidenciaDAO::new);
        agregarModulo("Historial de estados", "Consulta la trazabilidad de los pedidos.", HistorialEstadoDAO::new);
        agregarModulo("Usuarios", "Consulta las cuentas del sistema.", UsuarioDAO::new);
        agregarModulo("Roles", "Consulta los perfiles de acceso.", RolDAO::new);
    }

    private void agregarModulo(String nombre, String descripcion, Supplier<Dao> daoFactory) {
        JPanel pagina = new JPanel(new BorderLayout(0, 16));
        pagina.setBackground(FONDO);
        pagina.setBorder(new EmptyBorder(26, 30, 24, 30));
        JPanel encabezado = new JPanel(new BorderLayout(12, 8));
        encabezado.setOpaque(false);
        JPanel titulos = new JPanel();
        titulos.setOpaque(false);
        titulos.setLayout(new BoxLayout(titulos, BoxLayout.Y_AXIS));
        JLabel titulo = new JLabel(nombre);
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 23));
        titulo.setForeground(TEXTO);
        JLabel desc = new JLabel(descripcion);
        desc.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        desc.setForeground(GRIS);
        titulos.add(titulo);
        titulos.add(Box.createVerticalStrut(5));
        titulos.add(desc);
        DefaultTableModel modelo = new DefaultTableModel();
        JTable tabla = new JTable(modelo);
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        acciones.setOpaque(false);
        String nombreTabla = tablaDeModulo(nombre);
        Dao dao = daoFactory.get();
        JButton nuevo = botonPrimario("+  Registrar");
        nuevo.addActionListener(e -> ejecutarAccionCrud(() -> FormularioCrud.crear(pagina, nombreTabla, dao), modelo, tabla, dao, pagina));
        JButton editar = botonSecundario("Editar seleccionado");
        editar.addActionListener(e -> {
            Map<String, Object> fila = obtenerFilaSeleccionada(tabla, modelo);
            if (fila == null) { JOptionPane.showMessageDialog(pagina, "Selecciona un registro de la tabla.", "Editar", JOptionPane.INFORMATION_MESSAGE); return; }
            ejecutarAccionCrud(() -> FormularioCrud.actualizar(pagina, nombreTabla, dao, fila), modelo, tabla, dao, pagina);
        });
        JButton eliminar = botonSecundario("Eliminar seleccionado");
        eliminar.addActionListener(e -> {
            Map<String, Object> fila = obtenerFilaSeleccionada(tabla, modelo);
            if (fila == null) { JOptionPane.showMessageDialog(pagina, "Selecciona un registro de la tabla.", "Eliminar", JOptionPane.INFORMATION_MESSAGE); return; }
            Object id = fila.get(claveDeTabla(nombreTabla));
            int confirmar = JOptionPane.showConfirmDialog(pagina, "¿Eliminar el registro " + id + "? Esta acción puede estar restringida si existen registros relacionados.", "Confirmar eliminación", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (confirmar == JOptionPane.YES_OPTION) {
                try { dao.eliminar(Long.parseLong(id.toString())); cargarDatos(dao, modelo, tabla, pagina); }
                catch (Exception ex) { JOptionPane.showMessageDialog(pagina, mensajeError(ex), "No se pudo eliminar", JOptionPane.ERROR_MESSAGE); }
            }
        });
        acciones.add(nuevo); acciones.add(editar); acciones.add(eliminar);
        JButton recargar = botonSecundario("↻  Actualizar");
        acciones.add(recargar);
        encabezado.add(titulos, BorderLayout.CENTER);
        encabezado.add(acciones, BorderLayout.EAST);

        tabla.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tabla.setForeground(TEXTO);
        tabla.setBackground(SUPERFICIE);
        tabla.setRowHeight(36);
        tabla.setIntercellSpacing(new Dimension(0, 1));
        tabla.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        tabla.setFillsViewportHeight(true);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setGridColor(new Color(237, 239, 242));
        tabla.setShowVerticalLines(false);
        tabla.setSelectionBackground(new Color(255, 213, 174));
        tabla.setSelectionForeground(TEXTO);
        tabla.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 11));
        tabla.getTableHeader().setForeground(new Color(80, 87, 98));
        tabla.getTableHeader().setBackground(NARANJA_SUAVE);
        tabla.getTableHeader().setPreferredSize(new Dimension(0, 38));
        tabla.getTableHeader().setReorderingAllowed(false);
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createLineBorder(BORDE));
        scroll.getViewport().setBackground(SUPERFICIE);

        JPanel tablaContenedor = new JPanel(new BorderLayout());
        tablaContenedor.setBackground(SUPERFICIE);
        tablaContenedor.setBorder(BorderFactory.createLineBorder(BORDE));
        tablaContenedor.add(scroll, BorderLayout.CENTER);
        JPanel herramientas = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        herramientas.setOpaque(false);
        JTextField busqueda = new JTextField(22);
        busqueda.setPreferredSize(new Dimension(220, 34));
        JButton filtrar = botonSecundario("Buscar");
        JButton limpiar = botonTexto("Limpiar filtro");
        JLabel buscarLabel = new JLabel("Buscar en los registros");
        buscarLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        buscarLabel.setForeground(GRIS);
        herramientas.add(buscarLabel);
        herramientas.add(busqueda);
        herramientas.add(filtrar);
        herramientas.add(limpiar);
        JPanel inferior = new JPanel(new BorderLayout());
        inferior.setOpaque(false);
        inferior.add(herramientas, BorderLayout.WEST);
        pagina.add(encabezado, BorderLayout.NORTH);
        pagina.add(tablaContenedor, BorderLayout.CENTER);
        pagina.add(inferior, BorderLayout.SOUTH);

        Runnable cargar = () -> cargarDatos(dao, modelo, tabla, pagina);
        recargar.addActionListener(e -> cargar.run());
        filtrar.addActionListener(e -> filtrar(tabla, busqueda.getText()));
        busqueda.addActionListener(e -> filtrar.doClick());
        limpiar.addActionListener(e -> { busqueda.setText(""); tabla.setRowSorter(null); });
        contenido.add(pagina, nombre);
        SwingUtilities.invokeLater(cargar);
    }

    private JButton botonPrimario(String texto) {
        JButton boton = new JButton(texto);
        boton.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        boton.setOpaque(true);
        boton.setContentAreaFilled(true);
        boton.setBorderPainted(false);
        boton.setFont(new Font("Segoe UI", Font.BOLD, 11));
        boton.setForeground(Color.WHITE);
        boton.setBackground(ROJO);
        boton.setBorder(new EmptyBorder(10, 15, 10, 15));
        boton.setFocusPainted(false);
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return boton;
    }

    private JButton botonSecundario(String texto) {
        JButton boton = new JButton(texto);
        boton.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        boton.setOpaque(true);
        boton.setContentAreaFilled(true);
        boton.setBorderPainted(true);
        boton.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        boton.setForeground(TEXTO);
        boton.setBackground(Color.WHITE);
        boton.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDE), new EmptyBorder(8, 12, 8, 12)));
        boton.setFocusPainted(false);
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return boton;
    }

    private JButton botonTexto(String texto) {
        JButton boton = new JButton(texto);
        boton.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        boton.setOpaque(true);
        boton.setContentAreaFilled(true);
        boton.setBorderPainted(false);
        boton.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        boton.setForeground(ROJO);
        boton.setBackground(FONDO);
        boton.setBorder(new EmptyBorder(8, 10, 8, 10));
        boton.setFocusPainted(false);
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return boton;
    }

    private String tablaDeModulo(String modulo) {
        return switch (modulo) {
            case "Pedidos" -> "pedido"; case "Clientes" -> "cliente"; case "Productos" -> "producto";
            case "Inventario" -> "stock"; case "Detalle de pedidos" -> "detallepedido";
            case "Verificación de stock" -> "verificacionstock"; case "Preparación" -> "preparacion";
            case "Entregas" -> "entrega"; case "Reprogramaciones" -> "reprogramacion";
            case "Incidencias" -> "incidencia"; case "Historial de estados" -> "historialestado";
            case "Usuarios" -> "usuario"; case "Roles" -> "rol";
            default -> throw new IllegalArgumentException("Módulo no reconocido: " + modulo);
        };
    }

    private String claveDeTabla(String tabla) {
        return switch (tabla) {
            case "pedido" -> "id_pedido"; case "cliente" -> "id_cliente"; case "producto" -> "id_producto";
            case "stock" -> "id_stock"; case "detallepedido" -> "id_detalle"; case "verificacionstock" -> "id_verificacion";
            case "preparacion" -> "id_preparacion"; case "entrega" -> "id_entrega"; case "reprogramacion" -> "id_reprogramacion";
            case "incidencia" -> "id_incidencia"; case "historialestado" -> "id_historial";
            case "usuario" -> "id_usuario"; case "rol" -> "id_rol";
            default -> throw new IllegalArgumentException("Tabla no reconocida: " + tabla);
        };
    }

    private Map<String, Object> obtenerFilaSeleccionada(JTable tabla, DefaultTableModel modelo) {
        int vista = tabla.getSelectedRow();
        if (vista < 0) return null;
        int fila = tabla.convertRowIndexToModel(vista);
        Map<String, Object> datos = new LinkedHashMap<>();
        for (int col = 0; col < modelo.getColumnCount(); col++) datos.put(modelo.getColumnName(col), modelo.getValueAt(fila, col));
        return datos;
    }

    @FunctionalInterface private interface AccionCrud { boolean ejecutar() throws Exception; }
    private void ejecutarAccionCrud(AccionCrud accion, DefaultTableModel modelo, JTable tabla, Dao dao, Component parent) {
        try {
            if (accion.ejecutar()) {
                JOptionPane.showMessageDialog(parent, "Operación realizada correctamente.", "PlazaVea", JOptionPane.INFORMATION_MESSAGE);
                cargarDatos(dao, modelo, tabla, parent);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(parent, mensajeError(ex), "No se pudo completar la operación", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cargarDatos(Dao dao, DefaultTableModel modelo, JTable tabla, Component parent) {
        modelo.setRowCount(0);
        modelo.setColumnCount(0);
        new SwingWorker<List<Map<String, Object>>, Void>() {
            @Override protected List<Map<String, Object>> doInBackground() throws Exception {
                return dao.listarTodos();
            }
            @Override protected void done() {
                try {
                    List<Map<String, Object>> filas = get();
                    if (filas.isEmpty()) {
                        modelo.addColumn("Resultado");
                        modelo.addRow(new Object[]{"No hay registros disponibles."});
                        return;
                    }
                    filas.get(0).keySet().forEach(modelo::addColumn);
                    for (Map<String, Object> fila : filas) modelo.addRow(fila.values().toArray());
                    ajustarAnchoColumnas(tabla);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(parent, mensajeError(ex),
                        "No se pudo cargar la información", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    /** Ajusta cada columna al contenido sin comprimir las demás; el scroll horizontal queda disponible. */
    private void ajustarAnchoColumnas(JTable tabla) {
        javax.swing.table.TableColumnModel columnas = tabla.getColumnModel();
        for (int columna = 0; columna < columnas.getColumnCount(); columna++) {
            int ancho = tabla.getTableHeader().getFontMetrics(tabla.getTableHeader().getFont())
                .stringWidth(tabla.getColumnName(columna)) + 34;
            for (int fila = 0; fila < tabla.getRowCount(); fila++) {
                Object valor = tabla.getValueAt(fila, columna);
                if (valor != null) {
                    int anchoTexto = tabla.getFontMetrics(tabla.getFont()).stringWidth(valor.toString()) + 28;
                    ancho = Math.max(ancho, anchoTexto);
                }
            }
            columnas.getColumn(columna).setPreferredWidth(Math.max(105, Math.min(ancho, 360)));
        }
    }

    private void filtrar(JTable tabla, String texto) {
        if (!(tabla.getModel() instanceof DefaultTableModel)) return;
        if (tabla.getRowSorter() == null) tabla.setAutoCreateRowSorter(true);
        @SuppressWarnings("unchecked")
        javax.swing.table.TableRowSorter<DefaultTableModel> sorter =
            (javax.swing.table.TableRowSorter<DefaultTableModel>) tabla.getRowSorter();
        if (texto == null || texto.isBlank()) sorter.setRowFilter(null);
        else sorter.setRowFilter(RowFilter.regexFilter("(?i)" + java.util.regex.Pattern.quote(texto)));
    }

    private void verificarConexion() {
        estadoConexion.setText("● Verificando conexión a MySQL...");
        estadoConexion.setForeground(GRIS);
        new SwingWorker<String, Void>() {
            @Override protected String doInBackground() throws SQLException {
                try (Connection cn = ConexionBD.obtenerConexion()) {
                    return "Conectado a " + cn.getMetaData().getDatabaseProductName() + " "
                        + cn.getMetaData().getDatabaseProductVersion() + " | Base de datos: " + cn.getCatalog();
                }
            }
            @Override protected void done() {
                try {
                    estadoConexion.setText("● " + get());
                    estadoConexion.setForeground(new Color(20, 125, 70));
                } catch (Exception ex) {
                    estadoConexion.setText("● Sin conexión a MySQL");
                    estadoConexion.setForeground(ROJO);
                    JOptionPane.showMessageDialog(VistaEscritorio.this,
                        mensajeError(ex) + "\n\nVerifica DB_USER, DB_PASSWORD, DB_URL y que MySQL esté iniciado.",
                        "Error de conexión", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private String mensajeError(Exception ex) {
        Throwable causa = ex;
        while (causa.getCause() != null) causa = causa.getCause();
        return causa.getMessage() == null ? causa.toString() : causa.getMessage();
    }
}
