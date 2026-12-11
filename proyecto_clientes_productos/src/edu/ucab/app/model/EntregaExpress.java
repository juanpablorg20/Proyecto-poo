package edu.ucab.app.model;

// Entrega express: costo fijo de 10 más el 5 % del subtotal.
public class EntregaExpress extends ModalidadEntregaBase {

    public static final double COSTO_FIJO = 10;
    public static final double PORCENTAJE = 0.05;

    public EntregaExpress() {
        super("EXPRESS");
    }

    @Override
    protected double costoPara(double subtotal) {
        return COSTO_FIJO + subtotal * PORCENTAJE;
    }
}
