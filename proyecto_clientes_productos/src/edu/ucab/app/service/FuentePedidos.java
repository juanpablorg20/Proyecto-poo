package edu.ucab.app.service;

import edu.ucab.app.exception.ReglaNegocioException;
import java.util.List;

/** Lectura del almacén real. Cada llamada debe proyectar la información vigente. */
public interface FuentePedidos {
    List<PedidoVista> listarPedidos() throws ReglaNegocioException;
}
