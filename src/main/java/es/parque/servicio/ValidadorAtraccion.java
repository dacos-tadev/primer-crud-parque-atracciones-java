package es.parque.servicio;

import es.parque.modelo.Atraccion;
import es.parque.servicio.AtraccionInvalidaException.Campo;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Convierte el texto introducido en el formulario en una {@link Atraccion} válida.
 * Los límites coinciden con las columnas de la tabla MySQL (VARCHAR(100), VARCHAR(50), DECIMAL(10,2)).
 */
public final class ValidadorAtraccion {

    public static final int LONGITUD_MAX_NOMBRE = 100;
    public static final int LONGITUD_MAX_TIPO   = 50;
    public static final int LONGITUD_MAX_ZONA   = 50;

    public static final int CAPACIDAD_MIN = 1;
    public static final int CAPACIDAD_MAX = 9999;

    public static final BigDecimal PRECIO_MIN = new BigDecimal("0.01");
    public static final BigDecimal PRECIO_MAX = new BigDecimal("999.99");
    private static final int DECIMALES_PRECIO = 2;

    private ValidadorAtraccion() {
    }

    /**
     * Valida los campos en orden y construye la atracción.
     *
     * @param id identificador de la atracción, o 0 si es nueva
     * @throws AtraccionInvalidaException con el primer campo incorrecto encontrado
     */
    public static Atraccion crear(int id, String nombre, String tipo, String zona,
                                  String capacidad, String precio) throws AtraccionInvalidaException {
        return new Atraccion(
            id,
            validarTexto(nombre, LONGITUD_MAX_NOMBRE, Campo.NOMBRE, "Nombre inválido"),
            validarTexto(tipo,   LONGITUD_MAX_TIPO,   Campo.TIPO,   "Tipo inválido"),
            validarTexto(zona,   LONGITUD_MAX_ZONA,   Campo.ZONA,   "Zona inválida"),
            validarCapacidad(capacidad),
            validarPrecio(precio)
        );
    }

    private static String validarTexto(String valor, int longitudMaxima, Campo campo, String mensaje)
            throws AtraccionInvalidaException {
        String limpio = valor == null ? "" : valor.trim();
        if (limpio.isEmpty() || limpio.length() > longitudMaxima) {
            throw new AtraccionInvalidaException(campo, mensaje + " (1-" + longitudMaxima + " caracteres).");
        }
        return limpio;
    }

    private static int validarCapacidad(String texto) throws AtraccionInvalidaException {
        String mensaje = "Capacidad inválida (" + CAPACIDAD_MIN + "-" + CAPACIDAD_MAX + ").";
        int capacidad;
        try {
            capacidad = Integer.parseInt(texto == null ? "" : texto.trim());
        } catch (NumberFormatException e) {
            throw new AtraccionInvalidaException(Campo.CAPACIDAD, mensaje);
        }
        if (capacidad < CAPACIDAD_MIN || capacidad > CAPACIDAD_MAX) {
            throw new AtraccionInvalidaException(Campo.CAPACIDAD, mensaje);
        }
        return capacidad;
    }

    /** Acepta coma o punto decimal y redondea a céntimos. */
    private static BigDecimal validarPrecio(String texto) throws AtraccionInvalidaException {
        String mensaje = "Precio inválido (" + PRECIO_MIN + " - " + PRECIO_MAX + ").";
        BigDecimal precio;
        try {
            precio = new BigDecimal((texto == null ? "" : texto.trim()).replace(",", "."))
                .setScale(DECIMALES_PRECIO, RoundingMode.HALF_UP);
        } catch (NumberFormatException e) {
            throw new AtraccionInvalidaException(Campo.PRECIO, mensaje);
        }
        if (precio.compareTo(PRECIO_MIN) < 0 || precio.compareTo(PRECIO_MAX) > 0) {
            throw new AtraccionInvalidaException(Campo.PRECIO, mensaje);
        }
        return precio;
    }
}
