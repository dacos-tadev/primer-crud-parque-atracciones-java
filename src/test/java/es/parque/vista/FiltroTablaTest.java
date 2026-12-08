package es.parque.vista;

import org.junit.jupiter.api.Test;

import javax.swing.RowFilter;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class FiltroTablaTest {

    /** Aplica el filtro sobre una tabla con las mismas columnas que la vista y cuenta las filas visibles. */
    private static int filasVisibles(FiltroTabla filtro) {
        DefaultTableModel modelo = new DefaultTableModel(
            new Object[]{"ID", "Nombre", "Tipo", "Zona", "Capacidad", "Precio (€)"}, 0);
        modelo.addRow(new Object[]{1, "Montaña Rusa", "Adrenalina", "Norte", 24, "8.50"});
        modelo.addRow(new Object[]{2, "Tren",         "Terror",     "Este",  16, "6.00"});
        modelo.addRow(new Object[]{3, "Carrusel",     "Familiar",   "Centro", 40, "3.50"});
        modelo.addRow(new Object[]{4, "Caída Libre",  "adrenalina", "Norte",  8, "9.00"});

        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(modelo);
        RowFilter<Object, Object> rowFilter = filtro.crearFiltro();
        sorter.setRowFilter(rowFilter);
        return sorter.getViewRowCount();
    }

    @Test
    void opcionesSinFiltroDevuelvenNull() {
        assertNull(FiltroTabla.TODAS.crearFiltro());
        assertNull(FiltroTabla.SEPARADOR_TIPO.crearFiltro());
        assertNull(FiltroTabla.SEPARADOR_PRECIO.crearFiltro());
    }

    @Test
    void filtraPorTipoSinDistinguirMayusculas() {
        assertEquals(2, filasVisibles(FiltroTabla.TIPO_ADRENALINA));
        assertEquals(1, filasVisibles(FiltroTabla.TIPO_TERROR));
        assertEquals(0, filasVisibles(FiltroTabla.TIPO_AGUA));
    }

    @Test
    void filtraPorCapacidad() {
        assertEquals(2, filasVisibles(FiltroTabla.CAPACIDAD_ALTA));
        assertEquals(2, filasVisibles(FiltroTabla.CAPACIDAD_BAJA));
    }

    @Test
    void filtraPorRangoDePrecio() {
        assertEquals(1, filasVisibles(FiltroTabla.PRECIO_BAJO));
        assertEquals(1, filasVisibles(FiltroTabla.PRECIO_MEDIO));
        assertEquals(2, filasVisibles(FiltroTabla.PRECIO_ALTO));
    }

    @Test
    void laEtiquetaEsLoQueMuestraElDesplegable() {
        assertEquals("Precio 5–8 €", FiltroTabla.PRECIO_MEDIO.toString());
    }
}
