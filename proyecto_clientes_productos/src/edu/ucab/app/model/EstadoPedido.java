package edu.ucab.app.model;

// Estados posibles de un pedido. Cada estado sabe a cuáles puede pasar,
// así las reglas de transición viven en un solo lugar.
public enum EstadoPedido {
    CREADO, CONFIRMADO, PROCESADO, CANCELADO;

    // Solo un pedido recién creado admite cambios en productos o modalidad.
    public boolean permiteModificar() {
        return this == CREADO;
    }

    public boolean puedePasarA(EstadoPedido destino) {
        switch (this) {
            case CREADO:     return destino == CONFIRMADO || destino == CANCELADO;
            case CONFIRMADO: return destino == PROCESADO;
            default:         return false; // PROCESADO y CANCELADO son estados finales
        }
    }
}
