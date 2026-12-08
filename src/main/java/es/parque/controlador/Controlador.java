package es.parque.controlador;

import es.parque.bd.Database;
import es.parque.bd.DatabaseObjectDB;
import es.parque.dao.AtraccionDAO;
import es.parque.modelo.Atraccion;
import es.parque.servicio.AtraccionInvalidaException;
import es.parque.servicio.ExportadorCSV;
import es.parque.servicio.ValidadorAtraccion;
import es.parque.vista.FiltroTabla;
import es.parque.vista.UICRUD;
import es.parque.vista.VentanaEstadisticas;

import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.RowFilter;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Controlador del MVC: responde a los eventos de la vista, valida la entrada,
 * llama al DAO activo y refresca la vista con el resultado.
 */
public class Controlador {

    private static final String EXTENSION_CSV = ".csv";
    private static final String NOMBRE_CSV_POR_DEFECTO = "atracciones" + EXTENSION_CSV;

    private final UICRUD vista;
    private final AtraccionDAO daoMySQL;
    private final AtraccionDAO daoObjectDB;
    private AtraccionDAO daoActivo;

    public Controlador(UICRUD vista, AtraccionDAO daoMySQL, AtraccionDAO daoObjectDB) {
        this.vista = vista;
        this.daoMySQL = daoMySQL;
        this.daoObjectDB = daoObjectDB;
        this.daoActivo = daoMySQL;
        registrarEventos();
    }

    /** Carga los datos iniciales y muestra la ventana. */
    public void iniciar() {
        refrescarTabla();
        vista.setVisible(true);
    }

    private void registrarEventos() {
        vista.getBtnAlta().addActionListener(e -> darDeAlta());
        vista.getBtnModificacion().addActionListener(e -> modificar());
        vista.getBtnBaja().addActionListener(e -> darDeBaja());
        vista.getBtnCancelar().addActionListener(e -> vista.limpiarFormulario());

        vista.getTabla().getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                vista.cargarSeleccionEnFormulario();
            }
        });

        vista.getTxtBuscador().getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e)  { aplicarFiltros(); }
            @Override public void removeUpdate(DocumentEvent e)  { aplicarFiltros(); }
            @Override public void changedUpdate(DocumentEvent e) { aplicarFiltros(); }
        });
        vista.getComboFiltro().addActionListener(e -> aplicarFiltros());

        vista.getBtnExportarCSV().addActionListener(e -> exportarCSV());
        vista.getBtnEstadisticas().addActionListener(e -> mostrarEstadisticas());
        vista.getChkObjectDB().addActionListener(e -> cambiarBaseDeDatos());

        vista.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                cerrarAplicacion();
            }
        });
    }

    // ================================================================
    // CRUD
    // ================================================================

    private void darDeAlta() {
        Atraccion nueva = leerFormulario(0);
        if (nueva == null) {
            return;
        }
        if (daoActivo.insertar(nueva)) {
            vista.mostrarInformacion("Alta correcta", "Atracción añadida correctamente.");
            refrescarTablaYFormulario();
        } else {
            vista.mostrarError("Error en el alta", "No se pudo añadir la atracción.");
        }
    }

    private void modificar() {
        if (!hayFilaSeleccionada("modificar")) {
            return;
        }
        Atraccion modificada = leerFormulario(vista.getIdSeleccionado());
        if (modificada == null) {
            return;
        }
        if (daoActivo.actualizar(modificada)) {
            vista.mostrarInformacion("Modificación correcta", "Atracción modificada correctamente.");
            refrescarTablaYFormulario();
        } else {
            vista.mostrarError("Error en la modificación", "No se pudo modificar la atracción.");
        }
    }

    private void darDeBaja() {
        if (!hayFilaSeleccionada("eliminar")) {
            return;
        }
        String mensaje = "¿Estás seguro de que quieres eliminar la atracción \""
            + vista.getTxtNombre().getText() + "\"?\nEsta acción no se puede deshacer.";
        if (!vista.confirmar("Confirmar eliminación", mensaje, JOptionPane.WARNING_MESSAGE)) {
            return;
        }
        if (daoActivo.eliminar(vista.getIdSeleccionado())) {
            vista.mostrarInformacion("Baja correcta", "Atracción eliminada correctamente.");
            refrescarTablaYFormulario();
        } else {
            vista.mostrarError("Error en la baja", "No se pudo eliminar la atracción.");
        }
    }

    /** Devuelve la atracción del formulario, o null (tras avisar al usuario) si algún campo no es válido. */
    private Atraccion leerFormulario(int id) {
        vista.limpiarMarcasDeError();
        try {
            return ValidadorAtraccion.crear(id,
                vista.getTxtNombre().getText(),
                vista.getTxtTipo().getText(),
                vista.getTxtZona().getText(),
                vista.getTxtCapacidad().getText(),
                vista.getTxtPrecio().getText());
        } catch (AtraccionInvalidaException ex) {
            vista.marcarCampoInvalido(ex.getCampo());
            vista.mostrarAviso("Error de validación", ex.getMessage());
            return null;
        }
    }

    private boolean hayFilaSeleccionada(String accion) {
        if (vista.getIdSeleccionado() != UICRUD.SIN_SELECCION) {
            return true;
        }
        vista.mostrarAviso("Sin selección", "Selecciona una atracción de la tabla antes de " + accion + ".");
        return false;
    }

    private void refrescarTabla() {
        vista.mostrarAtracciones(daoActivo.obtenerTodos());
    }

    private void refrescarTablaYFormulario() {
        refrescarTabla();
        vista.limpiarFormulario();
    }

    // ================================================================
    // BÚSQUEDA Y FILTROS
    // ================================================================

    /** Combina el texto del buscador y la opción del desplegable (ambos deben cumplirse). */
    private void aplicarFiltros() {
        List<RowFilter<Object, Object>> filtros = new ArrayList<>();

        String texto = vista.getTxtBuscador().getText().trim();
        if (!texto.isEmpty()) {
            // Pattern.quote: el texto se busca literal, así "(" o "[" no rompen la expresión regular
            filtros.add(RowFilter.regexFilter("(?i)" + Pattern.quote(texto)));
        }

        FiltroTabla seleccion = vista.getFiltroSeleccionado();
        RowFilter<Object, Object> filtroDesplegable = seleccion == null ? null : seleccion.crearFiltro();
        if (filtroDesplegable != null) {
            filtros.add(filtroDesplegable);
        }

        vista.getSorter().setRowFilter(filtros.isEmpty() ? null : RowFilter.andFilter(filtros));
    }

    // ================================================================
    // HERRAMIENTAS
    // ================================================================

    /** Exporta las filas visibles (ya filtradas) a CSV. */
    private void exportarCSV() {
        List<String[]> filas = vista.obtenerFilasVisibles();
        if (filas.isEmpty()) {
            vista.mostrarAviso("Sin datos", "No hay datos visibles para exportar.");
            return;
        }

        File archivo = pedirArchivoDestino();
        if (archivo == null) {
            return;
        }

        try {
            ExportadorCSV.exportar(archivo, vista.getNombresColumnas(), filas);
            vista.mostrarInformacion("Éxito", "Exportación exitosa:\n" + archivo.getAbsolutePath());
        } catch (IOException ex) {
            vista.mostrarError("Error", "Error al exportar: " + ex.getMessage());
        }
    }

    private File pedirArchivoDestino() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Guardar como CSV");
        chooser.setSelectedFile(new File(NOMBRE_CSV_POR_DEFECTO));
        if (chooser.showSaveDialog(vista) != JFileChooser.APPROVE_OPTION) {
            return null;
        }

        File archivo = chooser.getSelectedFile();
        if (!archivo.getName().toLowerCase().endsWith(EXTENSION_CSV)) {
            archivo = new File(archivo.getAbsolutePath() + EXTENSION_CSV);
        }
        return archivo;
    }

    private void mostrarEstadisticas() {
        List<Atraccion> atracciones = daoActivo.obtenerTodos();
        if (atracciones.isEmpty()) {
            vista.mostrarInformacion("Sin datos", "No hay atracciones registradas para mostrar estadísticas.");
            return;
        }
        new VentanaEstadisticas(vista, atracciones).setVisible(true);
    }

    private void cambiarBaseDeDatos() {
        boolean usarObjectDB = vista.getChkObjectDB().isSelected();
        daoActivo = usarObjectDB ? daoObjectDB : daoMySQL;
        vista.mostrarInformacion("Base de datos", "Cambiado a " + (usarObjectDB ? "ObjectDB" : "MySQL") + ".");
        refrescarTablaYFormulario();
    }

    private void cerrarAplicacion() {
        if (!vista.confirmar("Confirmar salida", "¿Deseas cerrar la aplicación?", JOptionPane.QUESTION_MESSAGE)) {
            return;
        }
        Database.getInstancia().cerrarPool();
        DatabaseObjectDB.cerrarSiAbierta();
        System.exit(0);
    }
}
