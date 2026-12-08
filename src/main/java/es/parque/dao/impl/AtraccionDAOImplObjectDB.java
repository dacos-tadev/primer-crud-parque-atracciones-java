package es.parque.dao.impl;

import es.parque.bd.DatabaseObjectDB;
import es.parque.dao.AtraccionDAO;
import es.parque.modelo.Atraccion;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.PersistenceException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Implementación ObjectDB (JPA) del DAO. */
public class AtraccionDAOImplObjectDB implements AtraccionDAO {

    private static final Logger LOG = LoggerFactory.getLogger(AtraccionDAOImplObjectDB.class);

    private static final String JPQL_OBTENER_TODOS = "SELECT a FROM Atraccion a ORDER BY a.id";

    @Override
    public boolean insertar(Atraccion atraccion) {
        return ejecutarEnTransaccion("insertar", em -> {
            em.persist(atraccion);
            return true;
        });
    }

    @Override
    public List<Atraccion> obtenerTodos() {
        EntityManager em = crearEntityManager();
        try {
            return em.createQuery(JPQL_OBTENER_TODOS, Atraccion.class).getResultList();
        } catch (PersistenceException | IllegalStateException | IllegalArgumentException e) {
            LOG.error("ObjectDB obtener: {}", e.getMessage());
            return new ArrayList<>();
        } finally {
            em.close();
        }
    }

    @Override
    public boolean actualizar(Atraccion atraccion) {
        return ejecutarEnTransaccion("actualizar", em -> {
            em.merge(atraccion);
            return true;
        });
    }

    @Override
    public boolean eliminar(int id) {
        return ejecutarEnTransaccion("eliminar", em -> {
            Atraccion existente = em.find(Atraccion.class, id);
            if (existente == null) {
                return false;
            }
            em.remove(existente);
            return true;
        });
    }

    private EntityManager crearEntityManager() {
        return DatabaseObjectDB.getInstancia().getEmf().createEntityManager();
    }

    /**
     * Ejecuta una operación de escritura dentro de una transacción y hace rollback
     * si falla. Devuelve el resultado de la operación, o false si hubo error.
     */
    private boolean ejecutarEnTransaccion(String operacion, Predicate<EntityManager> accion) {
        EntityManager em = crearEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            boolean resultado = accion.test(em);
            tx.commit();
            return resultado;
        } catch (PersistenceException | IllegalStateException | IllegalArgumentException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            LOG.error("ObjectDB {}: {}", operacion, e.getMessage());
            return false;
        } finally {
            em.close();
        }
    }
}
