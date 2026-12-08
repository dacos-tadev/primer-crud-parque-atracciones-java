package es.parque.servicio;

import es.parque.modelo.Atraccion;
import es.parque.servicio.AtraccionInvalidaException.Campo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ValidadorAtraccionTest {

    private static Atraccion crearConPrecio(String precio) throws AtraccionInvalidaException {
        return ValidadorAtraccion.crear(0, "Río Bravo", "Agua", "Zona Sur", "20", precio);
    }

    private static Campo campoInvalido(String nombre, String tipo, String zona, String capacidad, String precio) {
        return assertThrows(AtraccionInvalidaException.class,
            () -> ValidadorAtraccion.crear(0, nombre, tipo, zona, capacidad, precio)).getCampo();
    }

    @Test
    void creaAtraccionConDatosValidosYRecortaEspacios() throws AtraccionInvalidaException {
        Atraccion a = ValidadorAtraccion.crear(7, "  Río Bravo ", " Agua", "Zona Sur ", " 20 ", " 5.75 ");

        assertEquals(7, a.getId());
        assertEquals("Río Bravo", a.getNombre());
        assertEquals("Agua", a.getTipo());
        assertEquals("Zona Sur", a.getZona());
        assertEquals(20, a.getCapacidad());
        assertEquals(new BigDecimal("5.75"), a.getPrecio());
    }

    @Test
    void aceptaComaDecimalYRedondeaACentimos() throws AtraccionInvalidaException {
        assertEquals(new BigDecimal("8.50"), crearConPrecio("8,5").getPrecio());
        assertEquals(new BigDecimal("3.46"), crearConPrecio("3.455").getPrecio());
    }

    @Test
    void aceptaLosLimitesDelRango() throws AtraccionInvalidaException {
        assertEquals(new BigDecimal("0.01"), crearConPrecio("0.01").getPrecio());
        assertEquals(new BigDecimal("999.99"), crearConPrecio("999.99").getPrecio());
        assertEquals(9999, ValidadorAtraccion.crear(0, "A", "B", "C", "9999", "1").getCapacidad());
    }

    @Test
    void rechazaNombreVacioODemasiadoLargo() {
        assertEquals(Campo.NOMBRE, campoInvalido("   ", "Agua", "Sur", "10", "5"));
        assertEquals(Campo.NOMBRE, campoInvalido("x".repeat(101), "Agua", "Sur", "10", "5"));
        assertEquals(Campo.NOMBRE, campoInvalido(null, "Agua", "Sur", "10", "5"));
    }

    @Test
    void rechazaTipoYZonaDeMasDe50Caracteres() {
        assertEquals(Campo.TIPO, campoInvalido("A", "x".repeat(51), "Sur", "10", "5"));
        assertEquals(Campo.ZONA, campoInvalido("A", "Agua", "x".repeat(51), "10", "5"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "abc", "0", "-5", "10000", "2.5"})
    void rechazaCapacidadesInvalidas(String capacidad) {
        assertEquals(Campo.CAPACIDAD, campoInvalido("A", "Agua", "Sur", capacidad, "5"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "gratis", "0", "0.004", "-1", "1000", "999.996"})
    void rechazaPreciosInvalidos(String precio) {
        assertEquals(Campo.PRECIO, campoInvalido("A", "Agua", "Sur", "10", precio));
    }

    @Test
    void informaDelPrimerCampoErroneo() {
        assertEquals(Campo.NOMBRE, campoInvalido("", "", "", "x", "x"));
    }
}
