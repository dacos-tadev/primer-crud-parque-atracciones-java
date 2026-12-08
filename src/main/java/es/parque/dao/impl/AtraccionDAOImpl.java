package es.parque.dao.impl;

import es.parque.bd.Database;
import es.parque.dao.AtraccionDAO;
import es.parque.modelo.Atraccion;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Implementación MySQL del DAO, usando JDBC sobre el pool de {@link Database}. */
public class AtraccionDAOImpl implements AtraccionDAO {

    private static final Logger LOG = LoggerFactory.getLogger(AtraccionDAOImpl.class);

    private static final String SQL_INSERTAR =
        "INSERT INTO atracciones (nombre, tipo, zona, capacidad, precio) " +
        "VALUES (?, ?, ?, ?, ?)";

    private static final String SQL_OBTENER_TODOS =
        "SELECT id, nombre, tipo, zona, capacidad, precio " +
        "FROM atracciones ORDER BY id";

    private static final String SQL_ACTUALIZAR =
        "UPDATE atracciones " +
        "SET nombre=?, tipo=?, zona=?, capacidad=?, precio=? " +
        "WHERE id=?";

    private static final String SQL_ELIMINAR =
        "DELETE FROM atracciones WHERE id=?";

    private static final int POSICION_ID_EN_UPDATE = 6;

    @Override
    public boolean insertar(Atraccion atraccion) {
        try (Connection con = Database.getInstancia().getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_INSERTAR)) {

            rellenarCampos(ps, atraccion);
            return ps.executeUpdate() >= 1;

        } catch (SQLException e) {
            LOG.error("Error al insertar atracción: {}", e.getMessage());
            return false;
        }
    }

    @Override
    public List<Atraccion> obtenerTodos() {
        List<Atraccion> lista = new ArrayList<>();

        try (Connection con = Database.getInstancia().getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_OBTENER_TODOS);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(leerAtraccion(rs));
            }

        } catch (SQLException e) {
            LOG.error("Error al obtener atracciones: {}", e.getMessage());
        }

        return lista;
    }

    @Override
    public boolean actualizar(Atraccion atraccion) {
        try (Connection con = Database.getInstancia().getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR)) {

            rellenarCampos(ps, atraccion);
            ps.setInt(POSICION_ID_EN_UPDATE, atraccion.getId());
            return ps.executeUpdate() >= 1;

        } catch (SQLException e) {
            LOG.error("Error al actualizar atracción: {}", e.getMessage());
            return false;
        }
    }

    @Override
    public boolean eliminar(int id) {
        try (Connection con = Database.getInstancia().getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_ELIMINAR)) {

            ps.setInt(1, id);
            return ps.executeUpdate() >= 1;

        } catch (SQLException e) {
            LOG.error("Error al eliminar atracción: {}", e.getMessage());
            return false;
        }
    }

    /** Asigna los 5 campos comunes a INSERT y UPDATE, en el orden de las consultas SQL. */
    private static void rellenarCampos(PreparedStatement ps, Atraccion atraccion) throws SQLException {
        ps.setString    (1, atraccion.getNombre());
        ps.setString    (2, atraccion.getTipo());
        ps.setString    (3, atraccion.getZona());
        ps.setInt       (4, atraccion.getCapacidad());
        ps.setBigDecimal(5, atraccion.getPrecio());
    }

    private static Atraccion leerAtraccion(ResultSet rs) throws SQLException {
        return new Atraccion(
            rs.getInt       ("id"),
            rs.getString    ("nombre"),
            rs.getString    ("tipo"),
            rs.getString    ("zona"),
            rs.getInt       ("capacidad"),
            rs.getBigDecimal("precio")
        );
    }
}
