package edu.ucab.app.exception;

/** Error recuperable asociado a una regla de los pedidos. */
public class CantidadInvalidaException extends ReglaNegocioException {
    public CantidadInvalidaException(int cantidad) {
        super("La cantidad debe ser mayor que cero: " + cantidad + ".");
    }
}
