package es.parque.modelo;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.io.Serializable;
import java.math.BigDecimal;

@Entity
public class Atraccion implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private int        id;
    private String     nombre;
    private String     tipo;
    private String     zona;
    private int        capacidad;
    private BigDecimal precio; // BigDecimal: importe monetario exacto, coincide con DECIMAL(10,2) en MySQL

    /** Requerido por JPA/ObjectDB para reconstruir la entidad al leerla de la base de datos. */
    protected Atraccion() {
    }

    public Atraccion(int id, String nombre, String tipo,
                     String zona, int capacidad, BigDecimal precio) {
        this.id        = id;
        this.nombre    = nombre;
        this.tipo      = tipo;
        this.zona      = zona;
        this.capacidad = capacidad;
        this.precio    = precio;
    }

    public Atraccion(String nombre, String tipo, String zona,
                     int capacidad, BigDecimal precio) {
        this(0, nombre, tipo, zona, capacidad, precio);
    }

    /** Recaudación máxima de un ciclo de funcionamiento con todas las plazas ocupadas. */
    public BigDecimal calcularIngresoPorCiclo() {
        return precio.multiply(BigDecimal.valueOf(capacidad));
    }

    public int        getId()                          { return id; }
    public void       setId(int id)                    { this.id = id; }

    public String     getNombre()                      { return nombre; }
    public void       setNombre(String nombre)         { this.nombre = nombre; }

    public String     getTipo()                        { return tipo; }
    public void       setTipo(String tipo)             { this.tipo = tipo; }

    public String     getZona()                        { return zona; }
    public void       setZona(String zona)             { this.zona = zona; }

    public int        getCapacidad()                   { return capacidad; }
    public void       setCapacidad(int capacidad)      { this.capacidad = capacidad; }

    public BigDecimal getPrecio()                      { return precio; }
    public void       setPrecio(BigDecimal precio)     { this.precio = precio; }

    @Override
    public String toString() {
        return "Atraccion{id=" + id + ", nombre='" + nombre + "', tipo='" + tipo +
               "', zona='" + zona + "', capacidad=" + capacidad +
               ", precio=" + precio + "}";
    }
}
