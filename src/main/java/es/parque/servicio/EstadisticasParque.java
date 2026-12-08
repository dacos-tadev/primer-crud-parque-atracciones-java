package es.parque.servicio;

import es.parque.modelo.Atraccion;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Cálculos agregados sobre la colección de atracciones (sin dependencias de interfaz). */
public final class EstadisticasParque {

    private static final int ESCALA_DIVISION = 2;
    private static final BigDecimal CIEN = BigDecimal.valueOf(100);

    private EstadisticasParque() {
    }

    public static int capacidadTotal(List<Atraccion> atracciones) {
        int total = 0;
        for (Atraccion a : atracciones) {
            total += a.getCapacidad();
        }
        return total;
    }

    public static double capacidadMedia(List<Atraccion> atracciones) {
        if (atracciones.isEmpty()) {
            return 0;
        }
        return (double) capacidadTotal(atracciones) / atracciones.size();
    }

    /** Número de atracciones por zona, en orden de aparición. */
    public static Map<String, Integer> conteoPorZona(List<Atraccion> atracciones) {
        Map<String, Integer> conteo = new LinkedHashMap<>();
        for (Atraccion a : atracciones) {
            conteo.merge(a.getZona(), 1, Integer::sum);
        }
        return conteo;
    }

    /** Plazas totales por zona, en orden de aparición. */
    public static Map<String, Integer> capacidadPorZona(List<Atraccion> atracciones) {
        Map<String, Integer> capacidad = new LinkedHashMap<>();
        for (Atraccion a : atracciones) {
            capacidad.merge(a.getZona(), a.getCapacidad(), Integer::sum);
        }
        return capacidad;
    }

    public static BigDecimal ingresoTotalPorCiclo(List<Atraccion> atracciones) {
        BigDecimal total = BigDecimal.ZERO;
        for (Atraccion a : atracciones) {
            total = total.add(a.calcularIngresoPorCiclo());
        }
        return total;
    }

    /** Copia de la lista ordenada de mayor a menor ingreso por ciclo. */
    public static List<Atraccion> ordenarPorIngresoDescendente(List<Atraccion> atracciones) {
        List<Atraccion> ordenadas = new ArrayList<>(atracciones);
        ordenadas.sort(Comparator.comparing(Atraccion::calcularIngresoPorCiclo).reversed());
        return ordenadas;
    }

    /** Precio medio por tipo de atracción, redondeado a céntimos. */
    public static Map<String, BigDecimal> precioMedioPorTipo(List<Atraccion> atracciones) {
        Map<String, BigDecimal> suma = new LinkedHashMap<>();
        Map<String, Integer> conteo = new LinkedHashMap<>();
        for (Atraccion a : atracciones) {
            suma.merge(a.getTipo(), a.getPrecio(), BigDecimal::add);
            conteo.merge(a.getTipo(), 1, Integer::sum);
        }

        Map<String, BigDecimal> media = new LinkedHashMap<>();
        for (Map.Entry<String, BigDecimal> entrada : suma.entrySet()) {
            BigDecimal divisor = BigDecimal.valueOf(conteo.get(entrada.getKey()));
            media.put(entrada.getKey(), entrada.getValue().divide(divisor, ESCALA_DIVISION, RoundingMode.HALF_UP));
        }
        return media;
    }

    /** Porcentaje (0-100) que representa {@code parte} sobre {@code total}; 0 si el total es 0. */
    public static BigDecimal porcentaje(BigDecimal parte, BigDecimal total) {
        if (total.signum() == 0) {
            return BigDecimal.ZERO;
        }
        return parte.multiply(CIEN).divide(total, ESCALA_DIVISION, RoundingMode.HALF_UP);
    }
}
