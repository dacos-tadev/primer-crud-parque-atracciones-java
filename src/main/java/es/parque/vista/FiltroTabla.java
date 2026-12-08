package es.parque.vista;

import javax.swing.RowFilter;
import java.util.function.DoublePredicate;
import java.util.function.Supplier;
import java.util.regex.Pattern;

/**
 * Opciones del desplegable de filtros. Cada opción define su texto visible y el filtro
 * de filas que aplica; los separadores ("── Tipo ──") no filtran nada.
 */
public enum FiltroTabla {

    TODAS              ("Todas",            null),
    SEPARADOR_TIPO     ("── Tipo ──",       null),
    TIPO_ADRENALINA    ("Tipo: Adrenalina", () -> porTipo("Adrenalina")),
    TIPO_FAMILIAR      ("Tipo: Familiar",   () -> porTipo("Familiar")),
    TIPO_AGUA          ("Tipo: Agua",       () -> porTipo("Agua")),
    TIPO_TERROR        ("Tipo: Terror",     () -> porTipo("Terror")),
    SEPARADOR_CAPACIDAD("── Capacidad ──",  null),
    CAPACIDAD_ALTA     ("Capacidad > 20",   () -> porValor(UICRUD.COLUMNA_CAPACIDAD, c -> c > 20)),
    CAPACIDAD_BAJA     ("Capacidad ≤ 20",   () -> porValor(UICRUD.COLUMNA_CAPACIDAD, c -> c <= 20)),
    SEPARADOR_PRECIO   ("── Precio ──",     null),
    PRECIO_BAJO        ("Precio < 5 €",     () -> porValor(UICRUD.COLUMNA_PRECIO, p -> p < 5.0)),
    PRECIO_MEDIO       ("Precio 5–8 €",     () -> porValor(UICRUD.COLUMNA_PRECIO, p -> p >= 5.0 && p <= 8.0)),
    PRECIO_ALTO        ("Precio > 8 €",     () -> porValor(UICRUD.COLUMNA_PRECIO, p -> p > 8.0));

    private final String etiqueta;
    private final Supplier<RowFilter<Object, Object>> fabricaFiltro;

    FiltroTabla(String etiqueta, Supplier<RowFilter<Object, Object>> fabricaFiltro) {
        this.etiqueta = etiqueta;
        this.fabricaFiltro = fabricaFiltro;
    }

    /** Devuelve el filtro de filas de esta opción, o null si la opción no filtra. */
    public RowFilter<Object, Object> crearFiltro() {
        return fabricaFiltro == null ? null : fabricaFiltro.get();
    }

    /** JComboBox muestra el resultado de toString(). */
    @Override
    public String toString() {
        return etiqueta;
    }

    private static RowFilter<Object, Object> porTipo(String tipo) {
        return RowFilter.regexFilter("(?i)" + Pattern.quote(tipo), UICRUD.COLUMNA_TIPO);
    }

    private static RowFilter<Object, Object> porValor(int columna, DoublePredicate condicion) {
        return new RowFilter<Object, Object>() {
            @Override
            public boolean include(Entry<?, ?> entry) {
                double valor = Double.parseDouble(entry.getStringValue(columna).replace(",", "."));
                return condicion.test(valor);
            }
        };
    }
}
