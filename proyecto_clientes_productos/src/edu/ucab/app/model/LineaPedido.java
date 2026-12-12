package edu.ucab.app.model;

import edu.ucab.app.exception.CantidadInvalidaException;

// Un producto dentro de un pedido con su cantidad (composición con Pedido).
public class LineaPedido {

    private final Producto producto;
    private final int cantidad;

    public LineaPedido(Producto producto, int cantidad) throws CantidadInvalidaException {
        if (producto == null) {
            throw new IllegalArgumentException("El producto no puede ser nulo");
        }
        if (cantidad <= 0) {
            throw new CantidadInvalidaException(cantidad);
        }
        this.producto = producto;
        this.cantidad = cantidad;
    }

    public Producto getProducto() {
        return producto;
    }

    public int getCantidad() {
        return cantidad;
    }

    public double calcularSubtotal() {
        return producto.getPrecio() * cantidad;
    }

    @Override
    public String toString() {
        return producto.getId() + " - " + producto.getDescripcion() + " x " + cantidad;
    }
}
