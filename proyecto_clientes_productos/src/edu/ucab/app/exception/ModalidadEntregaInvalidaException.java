package edu.ucab.app.exception;

/** Error recuperable asociado a una regla de los pedidos. */
public class ModalidadEntregaInvalidaException extends ReglaNegocioException {
    public ModalidadEntregaInvalidaException(String modalidad) {
        super("Modalidad de entrega inválida: " + modalidad + ".");
    }
}
