package edu.ucab.app.exception;

/** Error recuperable asociado a una regla de los pedidos. */
public class ProductoRepetidoException extends ReglaNegocioException {
    public ProductoRepetidoException(String idProducto, String idPedido) {
        super("El producto '" + idProducto + "' ya pertenece al pedido '" + idPedido + "'.");
    }
}
