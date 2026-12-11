package edu.ucab.app.model;

// El cliente retira el pedido: sin costo adicional.
public class RetiroEnTienda extends ModalidadEntregaBase {

    public RetiroEnTienda() {
        super("RETIRO");
    }

    @Override
    protected double costoPara(double subtotal) {
        return 0;
    }
}
