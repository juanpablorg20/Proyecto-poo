package edu.ucab.app.service;

import edu.ucab.app.exception.EntidadNoEncontradaException;
import edu.ucab.app.exception.ReglaNegocioException;
import edu.ucab.app.model.CatalogoModalidades;
import edu.ucab.app.model.Cliente;
import edu.ucab.app.model.LineaPedido;
import edu.ucab.app.model.Pedido;
import edu.ucab.app.model.Producto;
import edu.ucab.app.repository.IRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

// Casos de uso de pedidos (FR-03 a FR-11). Busca las entidades y delega
// las reglas al propio Pedido; no sabe nada de la consola.
// Implementa PuertoPedidos, así la consola y las consultas lo usan directamente.
public class PedidoService extends ServicioBase<Pedido> implements PuertoPedidos {

    private final ClienteService clientes;
    private final ProductoService productos;
    private final CatalogoModalidades modalidades;

    public PedidoService(IRepository<Pedido> repositorio, ClienteService clientes,
                         ProductoService productos, CatalogoModalidades modalidades) {
        super(repositorio, "Pedido");
        this.clientes = Objects.requireNonNull(clientes);
        this.productos = Objects.requireNonNull(productos);
        this.modalidades = Objects.requireNonNull(modalidades);
    }

    public PedidoService(IRepository<Pedido> repositorio, ClienteService clientes, ProductoService productos) {
        this(repositorio, clientes, productos, CatalogoModalidades.porDefecto());
    }

    // FR-03: solo para clientes registrados; el ID del pedido no puede repetirse.
    @Override
    public void crear(String idPedido, String idCliente) throws ReglaNegocioException {
        Cliente cliente = clientes.buscarPorId(idCliente);
        guardarSiNoExiste(new Pedido(idPedido, cliente));
    }

    // FR-04
    @Override
    public void agregarProducto(String idPedido, String idProducto, int cantidad) throws ReglaNegocioException {
        Pedido pedido = buscarPorId(idPedido);
        Producto producto = productos.buscarPorId(idProducto);
        pedido.agregarProducto(producto, cantidad);
    }

    // FR-05
    @Override
    public void eliminarProducto(String idPedido, String idProducto) throws ReglaNegocioException {
        buscarPorId(idPedido).eliminarProducto(idProducto == null ? "" : idProducto.trim());
    }

    // FR-07
    @Override
    public void seleccionarEntrega(String idPedido, String modalidad) throws ReglaNegocioException {
        Pedido pedido = buscarPorId(idPedido);
        pedido.seleccionarModalidad(modalidades.obtener(modalidad));
    }

    // FR-09
    @Override
    public void confirmar(String idPedido) throws ReglaNegocioException {
        buscarPorId(idPedido).confirmar();
    }

    // FR-10
    @Override
    public void procesar(String idPedido) throws ReglaNegocioException {
        buscarPorId(idPedido).procesar();
    }

    // FR-11
    @Override
    public void cancelar(String idPedido) throws ReglaNegocioException {
        buscarPorId(idPedido).cancelar();
    }

    // FR-06 / FR-08: cálculos expuestos para quien los necesite.
    public double calcularSubtotal(String idPedido) throws EntidadNoEncontradaException {
        return buscarPorId(idPedido).calcularSubtotal();
    }

    public Double calcularTotal(String idPedido) throws EntidadNoEncontradaException {
        return buscarPorId(idPedido).calcularTotal();
    }

    public List<String> modalidadesDisponibles() {
        return modalidades.nombres();
    }

    // Proyección vigente e inmutable para las consultas (FR-12).
    @Override
    public List<PedidoVista> listarPedidos() {
        List<PedidoVista> vistas = new ArrayList<>();
        for (Pedido pedido : listar()) {
            vistas.add(aVista(pedido));
        }
        return List.copyOf(vistas);
    }

    private PedidoVista aVista(Pedido pedido) {
        List<String> detalle = new ArrayList<>();
        for (LineaPedido linea : pedido.getLineas()) {
            detalle.add(linea.toString());
        }
        String modalidad = pedido.getModalidad() == null ? null : pedido.getModalidad().getNombre();
        return new PedidoVista(pedido.getId(), pedido.getCliente().getId(), pedido.getEstado().name(),
                detalle, modalidad, pedido.calcularSubtotal(),
                pedido.calcularCostoEntrega(), pedido.calcularTotal());
    }
}
