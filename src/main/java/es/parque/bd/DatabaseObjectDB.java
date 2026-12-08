package es.parque.bd;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

public class DatabaseObjectDB {

    private static final String ARCHIVO_BD = "parque.odb";

    private static DatabaseObjectDB instancia;
    private EntityManagerFactory emf;

    private DatabaseObjectDB() {
        emf = Persistence.createEntityManagerFactory(ARCHIVO_BD);
    }

    public static DatabaseObjectDB getInstancia() {
        if (instancia == null) {
            instancia = new DatabaseObjectDB();
        }
        return instancia;
    }

    /**
     * Cierra la base de datos solo si llegó a abrirse, para no crear el archivo
     * .odb al salir cuando el usuario nunca ha usado ObjectDB.
     */
    public static void cerrarSiAbierta() {
        if (instancia != null) {
            instancia.cerrar();
        }
    }

    public EntityManagerFactory getEmf() {
        return emf;
    }

    public void cerrar() {
        if (emf != null && emf.isOpen()) {
            emf.close();
        }
    }
}
