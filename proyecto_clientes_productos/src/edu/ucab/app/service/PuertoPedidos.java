package edu.ucab.app.service;

import edu.ucab.app.exception.ReglaNegocioException;

/** Contrato propuesto para conectar la consola al servicio de pedidos del equipo. */
public interface PuertoPedidos extends FuentePedidos {
    void crear(String idPedido, String idCliente) throws ReglaNegocioException;
    void agregarProducto(String idPedido, String idProducto, int cantidad) throws ReglaNegocioException;
    void eliminarProducto(String idPedido, String idProducto) throws ReglaNegocioException;
    void seleccionarEntrega(String idPedido, String modalidad) throws ReglaNegocioException;
    void confirmar(String idPedido) throws ReglaNegocioException;
    void procesar(String idPedido) throws ReglaNegocioException;
    void cancelar(String idPedido) throws ReglaNegocioException;
}
