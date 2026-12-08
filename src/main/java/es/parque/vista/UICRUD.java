package es.parque.vista;

import es.parque.modelo.Atraccion;
import es.parque.servicio.AtraccionInvalidaException.Campo;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * Ventana principal (vista del MVC). Solo construye y expone componentes:
 * no accede a datos ni contiene lógica de negocio, eso es tarea del controlador.
 */
public class UICRUD extends JFrame {

    private static final long serialVersionUID = 1L;

    public static final int COLUMNA_ID        = 0;
    public static final int COLUMNA_NOMBRE    = 1;
    public static final int COLUMNA_TIPO      = 2;
    public static final int COLUMNA_ZONA      = 3;
    public static final int COLUMNA_CAPACIDAD = 4;
    public static final int COLUMNA_PRECIO    = 5;
    private static final String[] NOMBRES_COLUMNAS = {"ID", "Nombre", "Tipo", "Zona", "Capacidad", "Precio (€)"};
    private static final int[] ANCHOS_COLUMNAS = {40, 180, 110, 110, 80, 90};

    /** Valor de idSeleccionado cuando el formulario no está editando ninguna fila. */
    public static final int SIN_SELECCION = -1;

    private static final String FUENTE = "Segoe UI";
    /** Propiedad de Swing que impide interpretar como HTML textos introducidos por el usuario. */
    static final String DESACTIVAR_HTML = "html.disable";
    private static final Color AZUL_CORPORATIVO = new Color(30, 80, 160);
    private static final Color COLOR_CAMPO_ERROR = new Color(255, 204, 204);
    private static final Color COLOR_FILA_ALTERNA = new Color(240, 245, 255);

    // --- Tabla (centro) ---
    private JTable tabla;
    private DefaultTableModel modeloTabla;
    private TableRowSorter<DefaultTableModel> sorter;
    private JPanel panelCentroTabla;

    // --- Barra de herramientas ---
    private JTextField txtBuscador;
    private JComboBox<FiltroTabla> comboFiltro;
    private JButton btnExportarCSV;
    private JButton btnEstadisticas;
    private JCheckBox chkObjectDB;

    // --- Formulario (este) ---
    private JTextField txtNombre;
    private JTextField txtTipo;
    private JTextField txtZona;
    private JTextField txtCapacidad;
    private JTextField txtPrecio;
    private JButton btnAlta;
    private JButton btnModificacion;
    private JButton btnBaja;
    private JButton btnCancelar;
    private int idSeleccionado = SIN_SELECCION;

    public UICRUD() {
        inicializarVentana();
        construirUI();
    }

    private void inicializarVentana() {
        setTitle("🎢 Gestión Parque de Atracciones");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE); // el controlador pide confirmación
        setSize(1000, 600);
        setMinimumSize(new Dimension(850, 500));
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLayout(new BorderLayout(10, 10));
    }

    private void construirUI() {
        add(crearPanelTitulo(), BorderLayout.NORTH);
        configurarTabla();
        add(panelCentroTabla, BorderLayout.CENTER);
        add(crearPanelFormulario(), BorderLayout.EAST);
    }

    // ================================================================
    // PANEL NORTE: BANNER
    // ================================================================

    private JPanel crearPanelTitulo() {
        java.net.URL imgUrl = getClass().getResource("/banner.jpg");
        final Image imagenFondo = (imgUrl != null) ? new ImageIcon(imgUrl).getImage() : null;

        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER)) {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (imagenFondo != null) {
                    g.drawImage(imagenFondo, 0, 0, getWidth(), getHeight(), this);
                    g.setColor(new Color(0, 0, 0, 120)); // velo oscuro para que el título se lea sobre la foto
                    g.fillRect(0, 0, getWidth(), getHeight());
                } else {
                    setBackground(AZUL_CORPORATIVO);
                }
            }
        };

        panel.setBorder(BorderFactory.createEmptyBorder(25, 0, 25, 0));
        JLabel lblTitulo = new JLabel("SISTEMA DE GESTIÓN DE PARQUE");
        lblTitulo.setFont(new Font(FUENTE, Font.BOLD, 28));
        lblTitulo.setForeground(Color.WHITE);
        panel.add(lblTitulo);

        return panel;
    }

    // ================================================================
    // PANEL CENTRO: TABLA Y FILTROS
    // ================================================================

    private void configurarTabla() {
        modeloTabla = new DefaultTableModel(NOMBRES_COLUMNAS, 0) {
            private static final long serialVersionUID = 1L;

            @Override public boolean isCellEditable(int row, int col) { return false; }
        };

        tabla = new JTable(modeloTabla);
        sorter = new TableRowSorter<>(modeloTabla);
        tabla.setRowSorter(sorter);
        estilizarTabla();

        panelCentroTabla = new JPanel(new BorderLayout(0, 5));
        panelCentroTabla.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 5));
        panelCentroTabla.add(crearBarraHerramientas(), BorderLayout.NORTH);
        panelCentroTabla.add(new JScrollPane(tabla), BorderLayout.CENTER);
    }

    private void estilizarTabla() {
        tabla.setRowHeight(26);
        tabla.setFont(new Font(FUENTE, Font.PLAIN, 13));
        tabla.getTableHeader().setFont(new Font(FUENTE, Font.BOLD, 13));
        tabla.getTableHeader().setBackground(AZUL_CORPORATIVO);
        tabla.getTableHeader().setForeground(Color.WHITE);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Filas cebra para facilitar la lectura
        tabla.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                putClientProperty(DESACTIVAR_HTML, Boolean.TRUE); // un nombre "<html>..." se muestra literal
                if (!sel) {
                    setBackground(row % 2 == 0 ? Color.WHITE : COLOR_FILA_ALTERNA);
                }
                return this;
            }
        });

        for (int i = 0; i < ANCHOS_COLUMNAS.length; i++) {
            tabla.getColumnModel().getColumn(i).setPreferredWidth(ANCHOS_COLUMNAS[i]);
        }
    }

    private JPanel crearBarraHerramientas() {
        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        barra.setBackground(new Color(248, 250, 255));
        barra.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(210, 220, 240)));

        txtBuscador = new JTextField(15);
        comboFiltro = new JComboBox<>(FiltroTabla.values());
        btnExportarCSV = crearBotonEstilizado("Exportar CSV", new Color(40, 150, 90));
        btnEstadisticas = crearBotonEstilizado("Estadísticas", new Color(110, 50, 170));

        chkObjectDB = new JCheckBox("Usar ObjectDB");
        chkObjectDB.setFont(new Font(FUENTE, Font.BOLD, 12));
        chkObjectDB.setBackground(new Color(245, 247, 252));

        barra.add(new JLabel("🔍 Buscar:"));
        barra.add(txtBuscador);
        barra.add(new JLabel("  Filtro:"));
        barra.add(comboFiltro);
        barra.add(btnExportarCSV);
        barra.add(btnEstadisticas);
        barra.add(chkObjectDB);
        return barra;
    }

    // ================================================================
    // PANEL ESTE: FORMULARIO DE EDICIÓN
    // ================================================================

    private JPanel crearPanelFormulario() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setPreferredSize(new Dimension(280, 0));
        panel.setBackground(new Color(245, 248, 253));
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 1, 0, 0, new Color(210, 220, 235)),
            BorderFactory.createEmptyBorder(20, 15, 20, 15)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        JLabel lblTitulo = new JLabel("DETALLES DE ATRACCIÓN");
        lblTitulo.setFont(new Font(FUENTE, Font.BOLD, 14));
        lblTitulo.setForeground(new Color(30, 70, 150));
        gbc.gridwidth = 2; gbc.gridy = 0;
        panel.add(lblTitulo, gbc);

        gbc.gridwidth = 1;
        txtNombre    = agregarCampo(panel, gbc, "Nombre:", 1);
        txtTipo      = agregarCampo(panel, gbc, "Tipo:", 2);
        txtZona      = agregarCampo(panel, gbc, "Zona:", 3);
        txtCapacidad = agregarCampo(panel, gbc, "Capacidad:", 4);
        txtPrecio    = agregarCampo(panel, gbc, "Precio (€):", 5);

        gbc.gridy = 6; gbc.gridwidth = 2; gbc.insets = new Insets(15, 0, 10, 0);
        panel.add(new JSeparator(), gbc);

        agregarBotonesFormulario(panel, gbc);

        // Relleno final para empujar el formulario hacia arriba
        gbc.gridy = 9; gbc.weighty = 1.0;
        panel.add(new JLabel(), gbc);
        return panel;
    }

    private void agregarBotonesFormulario(JPanel panel, GridBagConstraints gbc) {
        btnAlta         = crearBotonEstilizado("ALTA", new Color(40, 140, 80));
        btnModificacion = crearBotonEstilizado("MODIFICAR", AZUL_CORPORATIVO);
        btnBaja         = crearBotonEstilizado("BAJA", new Color(180, 40, 40));
        btnCancelar     = crearBotonEstilizado("CANCELAR", new Color(100, 100, 100));

        gbc.gridwidth = 1; gbc.insets = new Insets(4, 4, 4, 4);
        gbc.gridy = 7; gbc.gridx = 0; panel.add(btnAlta, gbc);
        gbc.gridx = 1; panel.add(btnModificacion, gbc);
        gbc.gridy = 8; gbc.gridx = 0; panel.add(btnBaja, gbc);
        gbc.gridx = 1; panel.add(btnCancelar, gbc);
    }

    private JTextField agregarCampo(JPanel panel, GridBagConstraints gbc, String etiqueta, int fila) {
        gbc.gridx = 0; gbc.gridy = fila; gbc.weightx = 0.0;
        panel.add(new JLabel(etiqueta), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        JTextField campo = new JTextField();
        panel.add(campo, gbc);
        return campo;
    }

    private JButton crearBotonEstilizado(String texto, Color color) {
        JButton boton = new JButton(texto);
        boton.setFont(new Font(FUENTE, Font.BOLD, 11));
        boton.setBackground(color);
        boton.setForeground(Color.WHITE);
        boton.setFocusPainted(false);
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        boton.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        return boton;
    }

    // ================================================================
    // DATOS Y ESTADO
    // ================================================================

    public void mostrarAtracciones(List<Atraccion> atracciones) {
        modeloTabla.setRowCount(0);
        for (Atraccion a : atracciones) {
            modeloTabla.addRow(new Object[]{
                a.getId(),
                a.getNombre(),
                a.getTipo(),
                a.getZona(),
                a.getCapacidad(),
                a.getPrecio().setScale(2, RoundingMode.HALF_UP).toPlainString()
            });
        }
    }

    /**
     * Copia la fila seleccionada al formulario. Convierte el índice de la vista al del modelo
     * porque, con la tabla ordenada o filtrada, ambos índices no coinciden.
     */
    public void cargarSeleccionEnFormulario() {
        int filaVista = tabla.getSelectedRow();
        if (filaVista == -1) {
            return;
        }
        int fila = tabla.convertRowIndexToModel(filaVista);

        txtNombre.setText(String.valueOf(modeloTabla.getValueAt(fila, COLUMNA_NOMBRE)));
        txtTipo.setText(String.valueOf(modeloTabla.getValueAt(fila, COLUMNA_TIPO)));
        txtZona.setText(String.valueOf(modeloTabla.getValueAt(fila, COLUMNA_ZONA)));
        txtCapacidad.setText(String.valueOf(modeloTabla.getValueAt(fila, COLUMNA_CAPACIDAD)));
        txtPrecio.setText(String.valueOf(modeloTabla.getValueAt(fila, COLUMNA_PRECIO)));
        idSeleccionado = (int) modeloTabla.getValueAt(fila, COLUMNA_ID);
    }

    /** Filas tal y como se ven ahora (con búsqueda, filtro y orden aplicados). */
    public List<String[]> obtenerFilasVisibles() {
        List<String[]> filas = new ArrayList<>();
        for (int fila = 0; fila < tabla.getRowCount(); fila++) {
            String[] celdas = new String[tabla.getColumnCount()];
            for (int columna = 0; columna < celdas.length; columna++) {
                Object valor = tabla.getValueAt(fila, columna);
                celdas[columna] = valor != null ? valor.toString() : "";
            }
            filas.add(celdas);
        }
        return filas;
    }

    public String[] getNombresColumnas() {
        return NOMBRES_COLUMNAS.clone();
    }

    public void limpiarFormulario() {
        txtNombre.setText("");
        txtTipo.setText("");
        txtZona.setText("");
        txtCapacidad.setText("");
        txtPrecio.setText("");
        limpiarMarcasDeError();
        idSeleccionado = SIN_SELECCION;
        tabla.clearSelection();
    }

    public void limpiarMarcasDeError() {
        for (Campo campo : Campo.values()) {
            campoDeFormulario(campo).setBackground(Color.WHITE);
        }
    }

    public void marcarCampoInvalido(Campo campo) {
        JTextField campoTexto = campoDeFormulario(campo);
        campoTexto.setBackground(COLOR_CAMPO_ERROR);
        campoTexto.requestFocusInWindow();
    }

    private JTextField campoDeFormulario(Campo campo) {
        switch (campo) {
            case NOMBRE:    return txtNombre;
            case TIPO:      return txtTipo;
            case ZONA:      return txtZona;
            case CAPACIDAD: return txtCapacidad;
            case PRECIO:    return txtPrecio;
            default: throw new IllegalArgumentException("Campo sin componente asociado: " + campo);
        }
    }

    // ================================================================
    // DIÁLOGOS
    // ================================================================

    public void mostrarInformacion(String titulo, String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, titulo, JOptionPane.INFORMATION_MESSAGE);
    }

    public void mostrarAviso(String titulo, String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, titulo, JOptionPane.WARNING_MESSAGE);
    }

    public void mostrarError(String titulo, String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, titulo, JOptionPane.ERROR_MESSAGE);
    }

    public boolean confirmar(String titulo, String mensaje, int tipoMensaje) {
        int respuesta = JOptionPane.showConfirmDialog(this, mensaje, titulo, JOptionPane.YES_NO_OPTION, tipoMensaje);
        return respuesta == JOptionPane.YES_OPTION;
    }

    // ================================================================
    // GETTERS
    // ================================================================

    public JTable getTabla()                             { return tabla; }
    public TableRowSorter<DefaultTableModel> getSorter() { return sorter; }
    public JTextField getTxtNombre()                     { return txtNombre; }
    public JTextField getTxtTipo()                       { return txtTipo; }
    public JTextField getTxtZona()                       { return txtZona; }
    public JTextField getTxtCapacidad()                  { return txtCapacidad; }
    public JTextField getTxtPrecio()                     { return txtPrecio; }
    public int getIdSeleccionado()                       { return idSeleccionado; }
    public JButton getBtnAlta()                          { return btnAlta; }
    public JButton getBtnModificacion()                  { return btnModificacion; }
    public JButton getBtnBaja()                          { return btnBaja; }
    public JButton getBtnCancelar()                      { return btnCancelar; }
    public JTextField getTxtBuscador()                   { return txtBuscador; }
    public JButton getBtnExportarCSV()                   { return btnExportarCSV; }
    public JButton getBtnEstadisticas()                  { return btnEstadisticas; }
    public JCheckBox getChkObjectDB()                    { return chkObjectDB; }

    public FiltroTabla getFiltroSeleccionado() {
        return (FiltroTabla) comboFiltro.getSelectedItem();
    }

    public JComboBox<FiltroTabla> getComboFiltro() {
        return comboFiltro;
    }
}
