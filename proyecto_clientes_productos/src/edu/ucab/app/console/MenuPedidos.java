package edu.ucab.app.console;

import edu.ucab.app.exception.ReglaNegocioException;
import edu.ucab.app.service.PuertoPedidos;

/** Lee argumentos y delega todas las reglas del negocio al puerto de pedidos. */
public class MenuPedidos {
    private final PuertoPedidos servicio;
    private final Lector lector;
    private final FormatoConsola formato;

    public MenuPedidos(PuertoPedidos servicio, Lector lector, FormatoConsola formato) {
        this.servicio = servicio;
        this.lector = lector;
        this.formato = formato;
    }

    public void ejecutar() {
        if (servicio == null) {
            formato.aviso("Módulo de pedidos pendiente de integración.");
            return;
        }
        while (true) {
            formato.titulo("PEDIDOS");
            formato.texto("1. Crear pedido");
            formato.texto("2. Agregar producto");
            formato.texto("3. Eliminar producto");
            formato.texto("4. Seleccionar modalidad de entrega");
            formato.texto("5. Confirmar pedido");
            formato.texto("6. Procesar pedido");
            formato.texto("7. Cancelar pedido");
            formato.texto("8. Volver");
            int opcion = lector.leerOpcion();
            if (opcion == 8 || opcion == Lector.FIN_ENTRADA) return;
            try {
                switch (opcion) {
                    case 1:
                        servicio.crear(idPedido(), dato("ID del cliente: "));
                        break;
                    case 2:
                        servicio.agregarProducto(idPedido(), dato("ID del producto: "), cantidad());
                        break;
                    case 3:
                        servicio.eliminarProducto(idPedido(), dato("ID del producto: "));
                        break;
                    case 4:
                        String id = idPedido();
                        formato.texto("Modalidades: RETIRO, ESTANDAR, EXPRESS");
                        servicio.seleccionarEntrega(id, dato("Modalidad: "));
                        break;
                    case 5: servicio.confirmar(idPedido()); break;
                    case 6: servicio.procesar(idPedido()); break;
                    case 7: servicio.cancelar(idPedido()); break;
                    default: formato.aviso("Opción inválida."); continue;
                }
                formato.exito("Operación realizada correctamente.");
            } catch (ReglaNegocioException | IllegalArgumentException e) {
                formato.error(e.getMessage());
            }
        }
    }

    private String idPedido() { return dato("ID del pedido: "); }

    private String dato(String mensaje) {
        String valor = lector.pedirTexto(mensaje).trim();
        if (valor.isEmpty()) throw new IllegalArgumentException("El dato no puede estar vacío.");
        return valor;
    }

    private int cantidad() {
        String valor = dato("Cantidad: ");
        try { return Integer.parseInt(valor); }
        catch (NumberFormatException e) {
            throw new IllegalArgumentException("La cantidad debe ser un número entero.");
        }
    }
}
