package edu.ucab.app;

import edu.ucab.app.exception.*;
import edu.ucab.app.model.*;
import edu.ucab.app.repository.InMemoryRepository;
import edu.ucab.app.service.*;
import java.util.List;

/** Pruebas del dominio real de pedidos y modalidades (FR-03 a FR-12). */
public class PruebasPedidos {
    private static int pasadas, falladas;
    interface Accion { void ejecutar() throws Exception; }

    private static void prueba(String nombre, Accion accion) {
        try { accion.ejecutar(); pasadas++; System.out.println("OK: " + nombre); }
        catch (Exception | AssertionError e) { falladas++; System.out.println("FALLA: " + nombre + " - " + e); }
    }
    private static void afirma(boolean ok, String mensaje) {
        if (!ok) throw new AssertionError(mensaje);
    }
    private static void cerca(double esperado, Double real, String mensaje) {
        afirma(real != null && Math.abs(esperado - real) < 1e-9, mensaje + ": esperado " + esperado + ", real " + real);
    }
    private static void lanza(Class<? extends Exception> tipo, Accion accion) throws Exception {
        try { accion.ejecutar(); }
        catch (Exception e) {
            if (tipo.isInstance(e)) return;
            throw new AssertionError("Excepción inesperada: " + e);
        }
        throw new AssertionError("No se lanzó " + tipo.getSimpleName());
    }

    private static ClienteService clientes;
    private static ProductoService productos;

    // Escenario: clientes C1, C2; productos P1 (10), P2 (25.5); pedido A de C1.
    private static PedidoService servicio() throws Exception {
        clientes = new ClienteService(new InMemoryRepository<Cliente>());
        clientes.registrar("C1", "Ana"); clientes.registrar("C2", "Luis");
        productos = new ProductoService(new InMemoryRepository<Producto>());
        productos.registrar("P1", "Teclado", 10); productos.registrar("P2", "Mouse", 25.5);
        PedidoService s = new PedidoService(new InMemoryRepository<Pedido>(), clientes, productos);
        s.crear("A", "C1");
        return s;
    }
    private static PedidoVista vista(PedidoService s, String id) throws Exception {
        return new ConsultaService(s, clientes).buscarPorId(id);
    }

    public static void main(String[] args) {
        // ---- Modalidades ----
        prueba("Modalidades: retiro 0, estándar 5, express 10 + 5 %", () -> {
            cerca(0, new RetiroEnTienda().calcularCosto(200), "retiro");
            cerca(5, new EntregaEstandar().calcularCosto(200), "estándar");
            cerca(20, new EntregaExpress().calcularCosto(200), "express");
            cerca(10, new EntregaExpress().calcularCosto(0), "express vacío");
        });
        prueba("Modalidades: catálogo ignora mayúsculas y rechaza desconocidas", () -> {
            CatalogoModalidades c = CatalogoModalidades.porDefecto();
            afirma(c.obtener(" express ").getNombre().equals("EXPRESS"), "normaliza");
            afirma(c.nombres().equals(List.of("RETIRO", "ESTANDAR", "EXPRESS")), "nombres");
            lanza(ModalidadEntregaInvalidaException.class, () -> c.obtener("DRON"));
            lanza(ModalidadEntregaInvalidaException.class, () -> c.obtener(null));
        });
        prueba("Modalidades: extensible sin tocar Pedido (OCP)", () -> {
            CatalogoModalidades c = CatalogoModalidades.porDefecto();
            c.registrar(new ModalidadEntregaBase("NOCTURNA") {
                protected double costoPara(double subtotal) { return 7; }
            });
            Pedido p = new Pedido("X", new Cliente("C9", "Eva"));
            p.agregarProducto(new Producto("P9", "Cable", 3), 1);
            p.seleccionarModalidad(c.obtener("nocturna"));
            cerca(10, p.calcularTotal(), "total con modalidad nueva");
            lanza(IllegalArgumentException.class, () -> c.registrar(new EntregaEstandar()));
        });

        // ---- Creación ----
        prueba("FR-03: crea pedido en CREADO para cliente existente", () -> {
            PedidoService s = servicio();
            PedidoVista v = vista(s, "A");
            afirma(v.getEstado().equals("CREADO") && v.getIdCliente().equals("C1"), "estado/cliente");
            afirma(v.getProductos().isEmpty() && v.getSubtotal() == 0, "vacío");
            afirma(v.getModalidad() == null && v.getTotal() == null, "sin modalidad");
        });
        prueba("FR-03: cliente inexistente, ID repetido o vacío", () -> {
            PedidoService s = servicio();
            lanza(EntidadNoEncontradaException.class, () -> s.crear("B", "NO"));
            lanza(IdDuplicadoException.class, () -> s.crear("A", "C2"));
            lanza(IllegalArgumentException.class, () -> s.crear(" ", "C1"));
            afirma(s.listarPedidos().size() == 1, "no se guardó nada extra");
        });

        // ---- Productos ----
        prueba("FR-04/05: agregar y quitar productos", () -> {
            PedidoService s = servicio();
            s.agregarProducto("A", "P1", 2);
            s.agregarProducto("A", "P2", 1);
            afirma(vista(s, "A").getProductos().size() == 2, "dos líneas");
            s.eliminarProducto("A", "P1");
            afirma(vista(s, "A").getProductos().equals(List.of("P2 - Mouse x 1")), "queda P2");
        });
        prueba("FR-04/05: errores al agregar o quitar", () -> {
            PedidoService s = servicio();
            s.agregarProducto("A", "P1", 1);
            lanza(ProductoRepetidoException.class, () -> s.agregarProducto("A", "P1", 3));
            lanza(CantidadInvalidaException.class, () -> s.agregarProducto("A", "P2", 0));
            lanza(EntidadNoEncontradaException.class, () -> s.agregarProducto("A", "NO", 1));
            lanza(EntidadNoEncontradaException.class, () -> s.agregarProducto("NO", "P1", 1));
            lanza(ProductoNoIncluidoException.class, () -> s.eliminarProducto("A", "P2"));
            afirma(vista(s, "A").getProductos().equals(List.of("P1 - Teclado x 1")), "estado intacto");
        });

        // ---- Cálculos ----
        prueba("FR-06/08: subtotal y total con cada modalidad", () -> {
            PedidoService s = servicio();
            s.agregarProducto("A", "P1", 3);   // 30
            s.agregarProducto("A", "P2", 2);   // 51
            cerca(81, s.calcularSubtotal("A"), "subtotal");
            s.seleccionarEntrega("A", "retiro");
            cerca(81, s.calcularTotal("A"), "retiro");
            s.seleccionarEntrega("A", "ESTANDAR");
            cerca(86, s.calcularTotal("A"), "estándar");
            s.seleccionarEntrega("A", "Express");
            PedidoVista v = vista(s, "A");
            cerca(14.05, v.getCostoEntrega(), "costo express");
            cerca(95.05, v.getTotal(), "total express");
        });
        prueba("FR-08: el costo express se recalcula al cambiar productos", () -> {
            PedidoService s = servicio();
            s.agregarProducto("A", "P1", 10); // 100
            s.seleccionarEntrega("A", "EXPRESS");
            cerca(115, s.calcularTotal("A"), "antes");
            s.eliminarProducto("A", "P1");
            cerca(10, s.calcularTotal("A"), "después");
        });
        prueba("FR-07: modalidad inválida no cambia la actual", () -> {
            PedidoService s = servicio();
            s.seleccionarEntrega("A", "ESTANDAR");
            lanza(ModalidadEntregaInvalidaException.class, () -> s.seleccionarEntrega("A", "AVION"));
            afirma(vista(s, "A").getModalidad().equals("ESTANDAR"), "se conserva");
        });

        // ---- Estados ----
        prueba("FR-09/10: CREADO -> CONFIRMADO -> PROCESADO", () -> {
            PedidoService s = servicio();
            s.agregarProducto("A", "P1", 1);
            s.seleccionarEntrega("A", "RETIRO");
            s.confirmar("A");
            afirma(vista(s, "A").getEstado().equals("CONFIRMADO"), "confirmado");
            s.procesar("A");
            afirma(vista(s, "A").getEstado().equals("PROCESADO"), "procesado");
        });
        prueba("FR-09: no se confirma vacío ni sin modalidad", () -> {
            PedidoService s = servicio();
            s.seleccionarEntrega("A", "RETIRO");
            lanza(PedidoVacioException.class, () -> s.confirmar("A"));
            s.crear("B", "C2");
            s.agregarProducto("B", "P1", 1);
            lanza(ModalidadEntregaInvalidaException.class, () -> s.confirmar("B"));
            afirma(vista(s, "A").getEstado().equals("CREADO") && vista(s, "B").getEstado().equals("CREADO"), "siguen CREADO");
        });
        prueba("FR-10: no se procesa un pedido sin confirmar", () -> {
            PedidoService s = servicio();
            lanza(OperacionPedidoNoPermitidaException.class, () -> s.procesar("A"));
        });
        prueba("FR-11: cancelar solo en CREADO", () -> {
            PedidoService s = servicio();
            s.cancelar("A");
            afirma(vista(s, "A").getEstado().equals("CANCELADO"), "cancelado");
            lanza(OperacionPedidoNoPermitidaException.class, () -> s.cancelar("A"));
            s.crear("B", "C2");
            s.agregarProducto("B", "P1", 1);
            s.seleccionarEntrega("B", "EXPRESS");
            s.confirmar("B");
            lanza(OperacionPedidoNoPermitidaException.class, () -> s.cancelar("B"));
            s.procesar("B");
            lanza(OperacionPedidoNoPermitidaException.class, () -> s.cancelar("B"));
        });
        prueba("Pedido no CREADO no admite cambios de productos ni modalidad", () -> {
            PedidoService s = servicio();
            s.agregarProducto("A", "P1", 1);
            s.seleccionarEntrega("A", "ESTANDAR");
            s.confirmar("A");
            lanza(OperacionPedidoNoPermitidaException.class, () -> s.agregarProducto("A", "P2", 1));
            lanza(OperacionPedidoNoPermitidaException.class, () -> s.eliminarProducto("A", "P1"));
            lanza(OperacionPedidoNoPermitidaException.class, () -> s.seleccionarEntrega("A", "EXPRESS"));
        });

        // ---- Integración con consultas ----
        prueba("FR-12: consultas sobre el servicio real", () -> {
            PedidoService s = servicio();
            s.crear("B", "C2");
            s.crear("C", "C1");
            s.cancelar("C");
            ConsultaService q = new ConsultaService(s, clientes);
            afirma(q.listarTodos().size() == 3, "todos");
            afirma(q.buscarPorCliente("C1").size() == 2, "por cliente");
            afirma(q.buscarPorEstado("cancelado").size() == 1, "por estado");
        });
        prueba("La lista de líneas devuelta no modifica el pedido", () -> {
            Pedido p = new Pedido("X", new Cliente("C9", "Eva"));
            p.agregarProducto(new Producto("P9", "Cable", 3), 1);
            lanza(UnsupportedOperationException.class, () -> p.getLineas().clear());
            afirma(p.getLineas().size() == 1, "intacto");
        });

        System.out.println();
        System.out.println("Pasadas: " + pasadas + " | Falladas: " + falladas);
        if (falladas > 0) System.exit(1);
    }
}
