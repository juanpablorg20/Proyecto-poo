package edu.ucab.app.service;

import edu.ucab.app.exception.EntidadNoEncontradaException;
import edu.ucab.app.exception.ReglaNegocioException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/** FR-12: consultas sin operaciones de escritura ni referencias al dominio mutable. */
public class ConsultaService {
    private final FuentePedidos fuente;
    private final ClienteService clientes;

    public ConsultaService(FuentePedidos fuente, ClienteService clientes) {
        this.fuente = Objects.requireNonNull(fuente);
        this.clientes = Objects.requireNonNull(clientes);
    }

    public PedidoVista buscarPorId(String id) throws ReglaNegocioException {
        String clave = normalizar(id);
        for (PedidoVista pedido : listarTodos()) {
            if (pedido.getId().equals(clave)) return pedido;
        }
        throw new EntidadNoEncontradaException("Pedido", clave);
    }

    public List<PedidoVista> listarTodos() throws ReglaNegocioException {
        return List.copyOf(fuente.listarPedidos());
    }

    public List<PedidoVista> buscarPorCliente(String idCliente) throws ReglaNegocioException {
        String clave = clientes.buscarPorId(idCliente).getId();
        List<PedidoVista> resultado = new ArrayList<>();
        for (PedidoVista pedido : listarTodos()) {
            if (pedido.getIdCliente().equals(clave)) resultado.add(pedido);
        }
        return List.copyOf(resultado);
    }

    public List<PedidoVista> buscarPorEstado(String estado) throws ReglaNegocioException {
        String clave = normalizar(estado).toUpperCase(Locale.ROOT);
        switch (clave) {
            case "CREADO": case "CONFIRMADO": case "PROCESADO": case "CANCELADO": break;
            default: throw new IllegalArgumentException("Estado no reconocido: " + clave);
        }
        List<PedidoVista> resultado = new ArrayList<>();
        for (PedidoVista pedido : listarTodos()) {
            if (pedido.getEstado().equals(clave)) resultado.add(pedido);
        }
        return List.copyOf(resultado);
    }

    private String normalizar(String texto) {
        return texto == null ? "" : texto.trim();
    }
}
