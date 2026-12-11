package edu.ucab.app.service;

import java.util.List;
import java.util.Objects;

/** Proyección de lectura: no expone referencias mutables del pedido real. */
public final class PedidoVista {
    private final String id;
    private final String idCliente;
    private final String estado;
    private final List<String> productos;
    private final String modalidad;
    private final double subtotal;
    private final Double costoEntrega;
    private final Double total;

    public PedidoVista(String id, String idCliente, String estado,
                       List<String> productos, String modalidad, double subtotal,
                       Double costoEntrega, Double total) {
        this.id = Objects.requireNonNull(id);
        this.idCliente = Objects.requireNonNull(idCliente);
        this.estado = Objects.requireNonNull(estado);
        this.productos = List.copyOf(productos);
        this.modalidad = modalidad;
        this.subtotal = subtotal;
        this.costoEntrega = costoEntrega;
        this.total = total;
    }

    public String getId() { return id; }
    public String getIdCliente() { return idCliente; }
    public String getEstado() { return estado; }
    public List<String> getProductos() { return productos; }
    public String getModalidad() { return modalidad; }
    public double getSubtotal() { return subtotal; }
    public Double getCostoEntrega() { return costoEntrega; }
    public Double getTotal() { return total; }
}
