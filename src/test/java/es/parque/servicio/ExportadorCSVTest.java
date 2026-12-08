package es.parque.servicio;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

class ExportadorCSVTest {

    private static final String BOM = "\uFEFF";
    private static final String SALTO = System.lineSeparator();

    @Test
    void dejaIntactasLasCeldasSinCaracteresEspeciales() {
        assertEquals("Carrusel Mágico", ExportadorCSV.escaparCelda("Carrusel Mágico"));
    }

    @Test
    void entrecomillaCeldasConSeparadorComillasOSaltos() {
        assertEquals("\"a;b\"", ExportadorCSV.escaparCelda("a;b"));
        assertEquals("\"El \"\"Tren\"\"\"", ExportadorCSV.escaparCelda("El \"Tren\""));
        assertEquals("\"linea1\nlinea2\"", ExportadorCSV.escaparCelda("linea1\nlinea2"));
    }

    @Test
    void convierteNullEnCeldaVacia() {
        assertEquals("", ExportadorCSV.escaparCelda(null));
    }

    @Test
    void escribeBomCabeceraYFilas() {
        StringWriter destino = new StringWriter();

        ExportadorCSV.escribir(destino,
            new String[]{"ID", "Nombre"},
            List.of(new String[]{"1", "Río; Bravo"}, new String[]{"2", "Tren"}));

        String esperado = BOM + "ID;Nombre" + SALTO + "1;\"Río; Bravo\"" + SALTO + "2;Tren" + SALTO;
        assertEquals(esperado, destino.toString());
    }

    @Test
    void exportarGuardaElArchivoEnUtf8(@TempDir Path carpeta) throws IOException {
        File archivo = carpeta.resolve("atracciones.csv").toFile();

        ExportadorCSV.exportar(archivo, new String[]{"Nombre"}, List.<String[]>of(new String[]{"Montaña"}));

        byte[] esperado = (BOM + "Nombre" + SALTO + "Montaña" + SALTO).getBytes(StandardCharsets.UTF_8);
        assertArrayEquals(esperado, Files.readAllBytes(archivo.toPath()));
    }
}
