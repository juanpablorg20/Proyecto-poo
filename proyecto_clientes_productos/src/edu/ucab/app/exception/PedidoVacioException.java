package edu.ucab.app.exception;

/** Error recuperable asociado a una regla de los pedidos. */
public class PedidoVacioException extends ReglaNegocioException {
    public PedidoVacioException(String idPedido) {
        super("El pedido '" + idPedido + "' está vacío.");
    }
}
