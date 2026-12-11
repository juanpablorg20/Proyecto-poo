package edu.ucab.app.console;

import edu.ucab.app.exception.ReglaNegocioException;
import edu.ucab.app.service.ConsultaService;
import edu.ucab.app.service.PedidoVista;
import java.util.List;
import java.util.Locale;

/** Presenta los resultados de FR-12 sin modificar los pedidos. */
public class MenuConsultas {
    private final ConsultaService servicio;
    private final Lector lector;
    private final FormatoConsola formato;

    public MenuConsultas(ConsultaService servicio, Lector lector, FormatoConsola formato) {
        this.servicio = servicio;
        this.lector = lector;
        this.formato = formato;
    }

    public void ejecutar() {
        if (servicio == null) {
            formato.aviso("Consultas de pedidos pendientes de integración.");
            return;
        }
        while (true) {
            formato.titulo("CONSULTAS DE PEDIDOS");
            formato.texto("1. Buscar por ID");
            formato.texto("2. Listar todos");
            formato.texto("3. Buscar por cliente");
            formato.texto("4. Buscar por estado");
            formato.texto("5. Volver");
            int opcion = lector.leerOpcion();
            if (opcion == 5 || opcion == Lector.FIN_ENTRADA) return;
            try {
                switch (opcion) {
                    case 1: mostrar(servicio.buscarPorId(lector.pedirTexto("ID del pedido: "))); break;
                    case 2: listar(servicio.listarTodos()); break;
                    case 3: listar(servicio.buscarPorCliente(lector.pedirTexto("ID del cliente: "))); break;
                    case 4:
                        formato.texto("Estados: CREADO, CONFIRMADO, PROCESADO, CANCELADO");
                        listar(servicio.buscarPorEstado(lector.pedirTexto("Estado: ")));
                        break;
                    default: formato.aviso("Opción inválida.");
                }
            } catch (ReglaNegocioException | IllegalArgumentException e) {
                formato.error(e.getMessage());
            }
        }
    }

    private void listar(List<PedidoVista> pedidos) {
        if (pedidos.isEmpty()) formato.aviso("No se encontraron pedidos.");
        for (PedidoVista pedido : pedidos) mostrar(pedido);
    }

    private void mostrar(PedidoVista pedido) {
        formato.titulo("Pedido " + pedido.getId());
        formato.texto("Cliente: " + pedido.getIdCliente());
        formato.texto("Estado: " + pedido.getEstado());
        formato.texto("Productos:");
        if (pedido.getProductos().isEmpty()) formato.texto("  Sin productos.");
        for (String producto : pedido.getProductos()) formato.texto("  - " + producto);
        formato.texto("Modalidad: " + (pedido.getModalidad() == null ? "Sin seleccionar" : pedido.getModalidad()));
        formato.texto("Subtotal: " + dinero(pedido.getSubtotal()));
        formato.texto("Costo de entrega: " + dinero(pedido.getCostoEntrega()));
        formato.texto("Total: " + dinero(pedido.getTotal()));
    }

    private String dinero(Double valor) {
        return valor == null ? "No disponible" : String.format(Locale.ROOT, "%.2f", valor);
    }
}
