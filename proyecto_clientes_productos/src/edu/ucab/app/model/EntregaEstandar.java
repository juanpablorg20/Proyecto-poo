package edu.ucab.app.model;

// Entrega estándar: costo fijo de 5.
public class EntregaEstandar extends ModalidadEntregaBase {

    public static final double COSTO_FIJO = 5;

    public EntregaEstandar() {
        super("ESTANDAR");
    }

    @Override
    protected double costoPara(double subtotal) {
        return COSTO_FIJO;
    }
}
