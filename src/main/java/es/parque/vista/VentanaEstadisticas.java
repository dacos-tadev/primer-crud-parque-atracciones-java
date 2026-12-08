package es.parque.vista;

import es.parque.modelo.Atraccion;
import es.parque.servicio.EstadisticasParque;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Diálogo de estadísticas en tres pestañas. Los cálculos los hace {@link EstadisticasParque};
 * esta clase solo los presenta.
 */
public class VentanaEstadisticas extends JDialog {

    private static final long serialVersionUID = 1L;

    private static final String FUENTE = "Segoe UI";
    private static final Color MORADO = new Color(120, 60, 180);
    private static final Color AZUL_TITULO = new Color(30, 80, 160);
    private static final Color GRIS_DESCRIPCION = new Color(100, 100, 120);
    private static final Color FONDO = new Color(245, 247, 252);
    private static final Color BORDE_TARJETA = new Color(200, 210, 230);
    private static final int MIN_ATRACCIONES_PARA_COMPARAR = 2;

    private final List<Atraccion> atracciones;

    public VentanaEstadisticas(JFrame padre, List<Atraccion> atracciones) {
        super(padre, "Estadísticas del Parque", true);
        this.atracciones = atracciones;

        construirUI();

        setSize(680, 560);
        setMinimumSize(new Dimension(600, 500));
        setLocationRelativeTo(padre);
        setResizable(true);
    }

    private void construirUI() {
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(FONDO);

        JLabel titulo = new JLabel("Estadísticas del Parque", SwingConstants.CENTER);
        titulo.setFont(new Font(FUENTE, Font.BOLD, 18));
        titulo.setForeground(Color.WHITE);
        titulo.setOpaque(true);
        titulo.setBackground(MORADO);
        titulo.setBorder(BorderFactory.createEmptyBorder(14, 0, 14, 0));
        add(titulo, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font(FUENTE, Font.PLAIN, 13));
        tabs.addTab("Capacidad y Zonas",  crearTabCapacidadZonas());
        tabs.addTab("Ingresos y Precios", crearTabIngresosPrecios());
        tabs.addTab("Rentabilidad",       crearTabRentabilidad());
        add(tabs, BorderLayout.CENTER);

        add(crearBarraInferior(), BorderLayout.SOUTH);
    }

    private JPanel crearBarraInferior() {
        JButton btnCerrar = new JButton("Cerrar");
        btnCerrar.setFont(new Font(FUENTE, Font.BOLD, 13));
        btnCerrar.setBackground(MORADO);
        btnCerrar.setForeground(Color.WHITE);
        btnCerrar.setFocusPainted(false);
        btnCerrar.addActionListener(e -> dispose());

        JPanel sur = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        sur.setBackground(FONDO);
        sur.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 10));
        sur.add(btnCerrar);
        return sur;
    }

    // ================================================================
    // PESTAÑA 1: CAPACIDAD Y ZONAS
    // ================================================================

    private JPanel crearTabCapacidadZonas() {
        JPanel panel = crearPanelPestana();

        panel.add(crearTarjeta(
            "Capacidad Total Instalada",
            "Resumen de plazas operativas y densidad media de visitantes.",
            new String[][]{
                {"Total de atracciones", String.valueOf(atracciones.size())},
                {"Capacidad total", EstadisticasParque.capacidadTotal(atracciones) + " personas"},
                {"Media por atracción", String.format(Locale.US, "%.1f personas",
                    EstadisticasParque.capacidadMedia(atracciones))}
            }
        ));
        panel.add(Box.createVerticalStrut(15));

        panel.add(crearTarjetaTabla(
            "Densidad por Zona",
            "Distribución de la oferta de ocio según el sector del parque.",
            new String[]{"Zona", "Nº Atracciones", "Capacidad Total"},
            filasPorZona()
        ));

        return envolverEnScroll(panel);
    }

    private String[][] filasPorZona() {
        Map<String, Integer> conteo = EstadisticasParque.conteoPorZona(atracciones);
        Map<String, Integer> capacidad = EstadisticasParque.capacidadPorZona(atracciones);

        String[][] filas = new String[conteo.size()][];
        int i = 0;
        for (String zona : conteo.keySet()) {
            filas[i++] = new String[]{zona, conteo.get(zona) + " u.", capacidad.get(zona) + " plazas"};
        }
        return filas;
    }

    // ================================================================
    // PESTAÑA 2: INGRESOS Y PRECIOS
    // ================================================================

    private JPanel crearTabIngresosPrecios() {
        JPanel panel = crearPanelPestana();
        BigDecimal ingresoTotal = EstadisticasParque.ingresoTotalPorCiclo(atracciones);

        panel.add(crearTarjetaTabla(
            "Ingreso Máximo por Ciclo (Total: " + formatearEuros(ingresoTotal) + ")",
            "Estimación de recaudación por cada ciclo de operación con ocupación completa.",
            new String[]{"Atracción", "Precio", "Cap.", "Ingreso/ciclo"},
            filasIngresoPorAtraccion()
        ));
        panel.add(Box.createVerticalStrut(15));

        panel.add(crearTarjetaTabla(
            "Valor Medio por Categoría",
            "Análisis comparativo de tarifas medias según el tipo de experiencia.",
            new String[]{"Categoría", "Precio Promedio"},
            filasPrecioMedioPorTipo()
        ));

        return envolverEnScroll(panel);
    }

    private String[][] filasIngresoPorAtraccion() {
        List<Atraccion> ordenadas = EstadisticasParque.ordenarPorIngresoDescendente(atracciones);
        String[][] filas = new String[ordenadas.size()][];
        for (int i = 0; i < ordenadas.size(); i++) {
            Atraccion a = ordenadas.get(i);
            filas[i] = new String[]{
                a.getNombre(),
                formatearEuros(a.getPrecio()),
                String.valueOf(a.getCapacidad()),
                formatearEuros(a.calcularIngresoPorCiclo())
            };
        }
        return filas;
    }

    private String[][] filasPrecioMedioPorTipo() {
        Map<String, BigDecimal> medias = EstadisticasParque.precioMedioPorTipo(atracciones);
        String[][] filas = new String[medias.size()][];
        int i = 0;
        for (Map.Entry<String, BigDecimal> entrada : medias.entrySet()) {
            filas[i++] = new String[]{entrada.getKey(), formatearEuros(entrada.getValue())};
        }
        return filas;
    }

    // ================================================================
    // PESTAÑA 3: RENTABILIDAD
    // ================================================================

    private JPanel crearTabRentabilidad() {
        JPanel panel = crearPanelPestana();
        BigDecimal ingresoTotal = EstadisticasParque.ingresoTotalPorCiclo(atracciones);
        List<Atraccion> ordenadas = EstadisticasParque.ordenarPorIngresoDescendente(atracciones);

        panel.add(crearTarjetaTabla(
            "Contribución al Ingreso Total del Parque",
            "Porcentaje del ingreso total que genera cada atracción por ciclo completo a plena capacidad.",
            new String[]{"Atracción", "Tipo", "Ingreso/ciclo", "% del total"},
            filasContribucion(ordenadas, ingresoTotal)
        ));
        panel.add(Box.createVerticalStrut(15));

        if (ordenadas.size() >= MIN_ATRACCIONES_PARA_COMPARAR) {
            Atraccion mayor = ordenadas.get(0);
            Atraccion menor = ordenadas.get(ordenadas.size() - 1);
            panel.add(crearTarjeta(
                "Resumen de Contribución",
                "Comparativa entre la atracción que más y menos ingreso aporta por ciclo.",
                new String[][]{
                    {"Mayor contribución", mayor.getNombre() + " (" + porcentajeSobre(mayor, ingresoTotal) + ")"},
                    {"Menor contribución", menor.getNombre() + " (" + porcentajeSobre(menor, ingresoTotal) + ")"}
                }
            ));
        }

        return envolverEnScroll(panel);
    }

    private String[][] filasContribucion(List<Atraccion> ordenadas, BigDecimal ingresoTotal) {
        String[][] filas = new String[ordenadas.size()][];
        for (int i = 0; i < ordenadas.size(); i++) {
            Atraccion a = ordenadas.get(i);
            filas[i] = new String[]{
                a.getNombre(),
                a.getTipo(),
                formatearEuros(a.calcularIngresoPorCiclo()),
                porcentajeSobre(a, ingresoTotal)
            };
        }
        return filas;
    }

    // ================================================================
    // AUXILIARES
    // ================================================================

    private static String formatearEuros(BigDecimal importe) {
        return importe.setScale(2, RoundingMode.HALF_UP).toPlainString() + " €";
    }

    private static String porcentajeSobre(Atraccion atraccion, BigDecimal ingresoTotal) {
        return EstadisticasParque.porcentaje(atraccion.calcularIngresoPorCiclo(), ingresoTotal).toPlainString() + " %";
    }

    private JPanel crearPanelPestana() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        return panel;
    }

    private JPanel crearTarjeta(String titulo, String descripcion, String[][] filas) {
        JPanel tarjeta = crearContenedorTarjeta(5);
        tarjeta.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));
        tarjeta.add(crearEtiquetaTitulo(titulo), BorderLayout.NORTH);
        tarjeta.add(crearEtiquetaDescripcion(descripcion), BorderLayout.CENTER);

        JPanel datos = new JPanel(new GridLayout(filas.length, 2, 10, 4));
        datos.setBackground(Color.WHITE);
        for (String[] fila : filas) {
            JLabel clave = new JLabel(fila[0] + ":");
            clave.setFont(new Font(FUENTE, Font.PLAIN, 13));
            JLabel valor = new JLabel(fila[1]);
            valor.putClientProperty(UICRUD.DESACTIVAR_HTML, Boolean.TRUE);
            valor.setFont(new Font(FUENTE, Font.BOLD, 13));
            valor.setForeground(AZUL_TITULO);
            datos.add(clave);
            datos.add(valor);
        }
        tarjeta.add(datos, BorderLayout.SOUTH);
        return tarjeta;
    }

    private JPanel crearTarjetaTabla(String titulo, String descripcion, String[] columnas, String[][] datos) {
        JPanel tarjeta = crearContenedorTarjeta(8);

        JPanel cabecera = new JPanel(new BorderLayout(0, 4));
        cabecera.setBackground(Color.WHITE);
        cabecera.add(crearEtiquetaTitulo(titulo), BorderLayout.NORTH);
        cabecera.add(crearEtiquetaDescripcion(descripcion), BorderLayout.SOUTH);
        tarjeta.add(cabecera, BorderLayout.NORTH);

        DefaultTableModel modelo = new DefaultTableModel(datos, columnas) {
            private static final long serialVersionUID = 1L;

            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable miniTabla = new JTable(modelo);
        miniTabla.setFont(new Font(FUENTE, Font.PLAIN, 12));
        miniTabla.setRowHeight(22);
        miniTabla.getTableHeader().setFont(new Font(FUENTE, Font.BOLD, 12));
        miniTabla.getTableHeader().setBackground(new Color(235, 242, 255));
        miniTabla.setEnabled(false);
        ((JComponent) miniTabla.getDefaultRenderer(Object.class)).putClientProperty(UICRUD.DESACTIVAR_HTML, Boolean.TRUE);

        tarjeta.add(new JScrollPane(miniTabla), BorderLayout.CENTER);
        return tarjeta;
    }

    private JPanel crearContenedorTarjeta(int separacionVertical) {
        JPanel tarjeta = new JPanel(new BorderLayout(5, separacionVertical));
        tarjeta.setBackground(Color.WHITE);
        tarjeta.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDE_TARJETA, 1, true),
            BorderFactory.createEmptyBorder(12, 14, 12, 14)
        ));
        return tarjeta;
    }

    private JLabel crearEtiquetaTitulo(String texto) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(new Font(FUENTE, Font.BOLD, 14));
        etiqueta.setForeground(AZUL_TITULO);
        return etiqueta;
    }

    private JLabel crearEtiquetaDescripcion(String texto) {
        JLabel etiqueta = new JLabel("<html>" + texto + "</html>");
        etiqueta.setFont(new Font(FUENTE, Font.ITALIC, 12));
        etiqueta.setForeground(GRIS_DESCRIPCION);
        return etiqueta;
    }

    private JPanel envolverEnScroll(JPanel contenido) {
        JPanel envoltorio = new JPanel(new BorderLayout());
        envoltorio.setBackground(Color.WHITE);
        JScrollPane scroll = new JScrollPane(contenido);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        envoltorio.add(scroll, BorderLayout.CENTER);
        return envoltorio;
    }
}
