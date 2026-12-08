package es.parque.dao;

import es.parque.modelo.Atraccion;
import java.util.List;

public interface AtraccionDAO {

    // --- Create ---
    boolean insertar(Atraccion atraccion);

    // --- Read ---
    List<Atraccion> obtenerTodos();

    // --- Update ---
    boolean actualizar(Atraccion atraccion);

    // --- Delete ---
    boolean eliminar(int id);
}