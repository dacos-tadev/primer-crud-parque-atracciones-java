package es.parque.servicio;

import es.parque.modelo.Atraccion;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EstadisticasParqueTest {

    // Ingresos por ciclo: 24 × 8.50 = 204.00 | 16 × 6.00 = 96.00 | 40 × 3.50 = 140.00 → total 440.00
    private static final List<Atraccion> ATRACCIONES = List.of(
        new Atraccion("Montaña Rusa", "Adrenalina", "Norte",   24, new BigDecimal("8.50")),
        new Atraccion("Tren Terror",  "Terror",     "Este",    16, new BigDecimal("6.00")),
        new Atraccion("Carrusel",     "Familiar",   "Norte",   40, new BigDecimal("3.50"))
    );

    @Test
    void calculaCapacidadTotalYMedia() {
        assertEquals(80, EstadisticasParque.capacidadTotal(ATRACCIONES));
        assertEquals(80.0 / 3, EstadisticasParque.capacidadMedia(ATRACCIONES), 1e-9);
    }

    @Test
    void capacidadMediaDeListaVaciaEsCero() {
        assertEquals(0, EstadisticasParque.capacidadMedia(List.of()));
    }

    @Test
    void agrupaPorZonaRespetandoElOrdenDeAparicion() {
        assertEquals(Map.of("Norte", 2, "Este", 1), EstadisticasParque.conteoPorZona(ATRACCIONES));
        assertEquals(List.of("Norte", "Este"), List.copyOf(EstadisticasParque.conteoPorZona(ATRACCIONES).keySet()));
        assertEquals(Map.of("Norte", 64, "Este", 16), EstadisticasParque.capacidadPorZona(ATRACCIONES));
    }

    @Test
    void sumaElIngresoTotalSinErroresDeRedondeo() {
        assertEquals(new BigDecimal("440.00"), EstadisticasParque.ingresoTotalPorCiclo(ATRACCIONES));
    }

    @Test
    void ordenaPorIngresoDescendenteSinModificarLaLista() {
        List<Atraccion> ordenadas = EstadisticasParque.ordenarPorIngresoDescendente(ATRACCIONES);

        assertEquals(List.of("Montaña Rusa", "Carrusel", "Tren Terror"),
            ordenadas.stream().map(Atraccion::getNombre).toList());
        assertEquals("Montaña Rusa", ATRACCIONES.get(0).getNombre());
    }

    @Test
    void calculaPrecioMedioPorTipo() {
        List<Atraccion> dosAdrenalina = List.of(
            new Atraccion("A", "Adrenalina", "Z", 1, new BigDecimal("8.50")),
            new Atraccion("B", "Adrenalina", "Z", 1, new BigDecimal("9.00")));

        assertEquals(Map.of("Adrenalina", new BigDecimal("8.75")),
            EstadisticasParque.precioMedioPorTipo(dosAdrenalina));
    }

    @Test
    void calculaPorcentajeYEvitaDividirPorCero() {
        assertEquals(new BigDecimal("46.36"),
            EstadisticasParque.porcentaje(new BigDecimal("204.00"), new BigDecimal("440.00")));
        assertEquals(BigDecimal.ZERO, EstadisticasParque.porcentaje(BigDecimal.TEN, BigDecimal.ZERO));
    }
}
