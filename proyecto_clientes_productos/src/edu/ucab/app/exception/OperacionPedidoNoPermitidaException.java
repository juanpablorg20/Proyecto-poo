package edu.ucab.app.exception;

/** Error recuperable asociado a una regla de los pedidos. */
public class OperacionPedidoNoPermitidaException extends ReglaNegocioException {
    public OperacionPedidoNoPermitidaException(String operacion, String idPedido, String estado) {
        super("No se puede " + operacion + " el pedido '" + idPedido + "' en estado " + estado + ".");
    }
}
