package edu.ucab.app.model;

// Estrategia de entrega (patrón Strategy). Cada modalidad calcula su propio
// costo; el pedido solo conoce esta interfaz. Para agregar una modalidad
// nueva basta con crear otra clase que la implemente (OCP).
public interface ModalidadEntrega {

    // Nombre en mayúsculas con el que se identifica (RETIRO, ESTANDAR, EXPRESS...).
    String getNombre();

    // Costo de entrega según el subtotal de los productos del pedido.
    double calcularCosto(double subtotal);
}
