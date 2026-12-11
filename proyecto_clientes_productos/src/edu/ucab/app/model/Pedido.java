package edu.ucab.app.model;

import edu.ucab.app.exception.CantidadInvalidaException;
import edu.ucab.app.exception.ModalidadEntregaInvalidaException;
import edu.ucab.app.exception.OperacionPedidoNoPermitidaException;
import edu.ucab.app.exception.PedidoVacioException;
import edu.ucab.app.exception.ProductoNoIncluidoException;
import edu.ucab.app.exception.ProductoRepetidoException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Pedido de un cliente existente. Protege sus propias reglas: cada
// operación valida antes de modificar, así un error no deja el pedido a medias.
public class Pedido implements Identificable {

    private final String id;
    private final Cliente cliente;
    private final Map<String, LineaPedido> lineas = new LinkedHashMap<>(); // clave: id del producto
    private EstadoPedido estado = EstadoPedido.CREADO;
    private ModalidadEntrega modalidad; // null hasta que se seleccione

    public Pedido(String id, Cliente cliente) {
        this.id = Validaciones.textoNoVacio("id", id);
        if (cliente == null) {
            throw new IllegalArgumentException("El pedido necesita un cliente");
        }
        this.cliente = cliente;
    }

    // ---------- Productos ----------

    public void agregarProducto(Producto producto, int cantidad)
            throws OperacionPedidoNoPermitidaException, ProductoRepetidoException, CantidadInvalidaException {
        exigirModificable("agregar productos a");
        if (lineas.containsKey(producto.getId())) {
            throw new ProductoRepetidoException(producto.getId(), id);
        }
        lineas.put(producto.getId(), new LineaPedido(producto, cantidad));
    }

    public void eliminarProducto(String idProducto)
            throws OperacionPedidoNoPermitidaException, ProductoNoIncluidoException {
        exigirModificable("quitar productos de");
        if (lineas.remove(idProducto) == null) {
            throw new ProductoNoIncluidoException(idProducto, id);
        }
    }

    // ---------- Entrega ----------

    public void seleccionarModalidad(ModalidadEntrega nueva)
            throws OperacionPedidoNoPermitidaException, ModalidadEntregaInvalidaException {
        exigirModificable("cambiar la modalidad de");
        if (nueva == null) {
            throw new ModalidadEntregaInvalidaException("(vacía)");
        }
        this.modalidad = nueva;
    }

    // ---------- Cálculos ----------

    public double calcularSubtotal() {
        double subtotal = 0;
        for (LineaPedido linea : lineas.values()) {
            subtotal += linea.calcularSubtotal();
        }
        return subtotal;
    }

    // Sin modalidad seleccionada no hay costo de entrega ni total (null).
    public Double calcularCostoEntrega() {
        return modalidad == null ? null : modalidad.calcularCosto(calcularSubtotal());
    }

    public Double calcularTotal() {
        Double costo = calcularCostoEntrega();
        return costo == null ? null : calcularSubtotal() + costo;
    }

    // ---------- Transiciones de estado ----------

    // CREADO -> CONFIRMADO. Requiere productos y una modalidad elegida.
    public void confirmar() throws OperacionPedidoNoPermitidaException, PedidoVacioException,
            ModalidadEntregaInvalidaException {
        exigirTransicion(EstadoPedido.CONFIRMADO, "confirmar");
        if (lineas.isEmpty()) {
            throw new PedidoVacioException(id);
        }
        if (modalidad == null) {
            throw new ModalidadEntregaInvalidaException("no seleccionada en el pedido '" + id + "'");
        }
        estado = EstadoPedido.CONFIRMADO;
    }

    // CONFIRMADO -> PROCESADO.
    public void procesar() throws OperacionPedidoNoPermitidaException {
        exigirTransicion(EstadoPedido.PROCESADO, "procesar");
        estado = EstadoPedido.PROCESADO;
    }

    // Solo un pedido en CREADO puede cancelarse.
    public void cancelar() throws OperacionPedidoNoPermitidaException {
        exigirTransicion(EstadoPedido.CANCELADO, "cancelar");
        estado = EstadoPedido.CANCELADO;
    }

    private void exigirModificable(String operacion) throws OperacionPedidoNoPermitidaException {
        if (!estado.permiteModificar()) {
            throw new OperacionPedidoNoPermitidaException(operacion, id, estado.name());
        }
    }

    private void exigirTransicion(EstadoPedido destino, String operacion)
            throws OperacionPedidoNoPermitidaException {
        if (!estado.puedePasarA(destino)) {
            throw new OperacionPedidoNoPermitidaException(operacion, id, estado.name());
        }
    }

    // ---------- Consultas ----------

    @Override
    public String getId() {
        return id;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public EstadoPedido getEstado() {
        return estado;
    }

    public ModalidadEntrega getModalidad() {
        return modalidad;
    }

    // Copia: desde fuera no se puede alterar el detalle del pedido.
    public List<LineaPedido> getLineas() {
        return List.copyOf(new ArrayList<>(lineas.values()));
    }

    public boolean estaVacio() {
        return lineas.isEmpty();
    }

    @Override
    public boolean equals(Object otro) {
        return otro instanceof Pedido && id.equals(((Pedido) otro).id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return "Pedido[id=" + id + ", cliente=" + cliente.getId() + ", estado=" + estado + "]";
    }
}
