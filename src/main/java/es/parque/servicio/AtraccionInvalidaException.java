package es.parque.servicio;

/** Indica qué campo del formulario no supera la validación y por qué. */
public class AtraccionInvalidaException extends Exception {

    private static final long serialVersionUID = 1L;

    public enum Campo { NOMBRE, TIPO, ZONA, CAPACIDAD, PRECIO }

    private final Campo campo;

    public AtraccionInvalidaException(Campo campo, String mensaje) {
        super(mensaje);
        this.campo = campo;
    }

    public Campo getCampo() {
        return campo;
    }
}
