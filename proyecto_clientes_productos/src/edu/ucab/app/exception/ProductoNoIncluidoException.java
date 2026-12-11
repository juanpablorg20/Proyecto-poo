package edu.ucab.app.exception;

/** Error recuperable asociado a una regla de los pedidos. */
public class ProductoNoIncluidoException extends ReglaNegocioException {
    public ProductoNoIncluidoException(String idProducto, String idPedido) {
        super("El producto '" + idProducto + "' no pertenece al pedido '" + idPedido + "'.");
    }
}
