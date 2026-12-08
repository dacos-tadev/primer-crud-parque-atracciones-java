package es.parque;

import es.parque.controlador.Controlador;
import es.parque.dao.impl.AtraccionDAOImpl;
import es.parque.dao.impl.AtraccionDAOImplObjectDB;
import es.parque.vista.UICRUD;

import javax.swing.SwingUtilities;

/** Punto de entrada: crea las piezas del MVC y las conecta. */
public final class App {

    private App() {
    }

    public static void main(String[] args) {
        // Swing exige crear y manipular la interfaz desde el hilo de eventos (EDT)
        SwingUtilities.invokeLater(() -> {
            UICRUD vista = new UICRUD();
            Controlador controlador = new Controlador(vista, new AtraccionDAOImpl(), new AtraccionDAOImplObjectDB());
            controlador.iniciar();
        });
    }
}
