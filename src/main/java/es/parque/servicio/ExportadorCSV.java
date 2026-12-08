package es.parque.servicio;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/** Genera CSV con separador ';' y BOM UTF-8, el formato que Excel en español abre directamente. */
public final class ExportadorCSV {

    public static final String SEPARADOR = ";";
    private static final char BOM_UTF8 = '\uFEFF';
    private static final String COMILLA = "\"";

    private ExportadorCSV() {
    }

    public static void exportar(File archivo, String[] cabecera, List<String[]> filas) throws IOException {
        try (Writer writer = new OutputStreamWriter(new FileOutputStream(archivo), StandardCharsets.UTF_8)) {
            escribir(writer, cabecera, filas);
        }
    }

    public static void escribir(Writer destino, String[] cabecera, List<String[]> filas) {
        PrintWriter pw = new PrintWriter(destino);
        pw.write(BOM_UTF8);
        pw.println(filaComoCSV(cabecera));
        for (String[] fila : filas) {
            pw.println(filaComoCSV(fila));
        }
        pw.flush();
    }

    public static String filaComoCSV(String[] celdas) {
        List<String> escapadas = new ArrayList<>();
        for (String celda : celdas) {
            escapadas.add(escaparCelda(celda));
        }
        return String.join(SEPARADOR, escapadas);
    }

    /** Entrecomilla la celda si contiene el separador, comillas o saltos de línea (RFC 4180). */
    public static String escaparCelda(String celda) {
        if (celda == null) {
            return "";
        }
        boolean requiereComillas = celda.contains(SEPARADOR) || celda.contains(COMILLA)
            || celda.contains("\n") || celda.contains("\r");
        if (!requiereComillas) {
            return celda;
        }
        return COMILLA + celda.replace(COMILLA, COMILLA + COMILLA) + COMILLA;
    }
}
