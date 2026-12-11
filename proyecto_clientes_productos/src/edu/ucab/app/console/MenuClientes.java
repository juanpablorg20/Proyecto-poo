package edu.ucab.app.console;

import edu.ucab.app.exception.EntidadNoEncontradaException;
import edu.ucab.app.exception.IdDuplicadoException;
import edu.ucab.app.model.Cliente;
import edu.ucab.app.service.ClienteService;
import java.io.PrintStream;
import java.util.List;

// Submenú de clientes: conserva las operaciones existentes y delega el formato.
public class MenuClientes {
    private final ClienteService servicio;
    private final Lector lector;
    private final FormatoConsola formato;

    public MenuClientes(ClienteService servicio, Lector lector, PrintStream salida) {
        this(servicio, lector, salida, new FormatoConsola(salida, false));
    }

    public MenuClientes(ClienteService servicio, Lector lector, PrintStream salida, FormatoConsola formato) {
        this.servicio = servicio;
        this.lector = lector;
        this.formato = formato;
    }

    public void ejecutar() {
        while (true) {
            formato.titulo("CLIENTES");
            formato.texto("1. Registrar  2. Listar  3. Buscar por ID  4. Volver");
            switch (lector.leerOpcion()) {
                case 1: registrar(); break;
                case 2: listar(); break;
                case 3: buscar(); break;
                case 4: case Lector.FIN_ENTRADA: return;
                default: formato.aviso("Opción inválida.");
            }
        }
    }

    private void registrar() {
        String id = lector.pedirTexto("ID: ");
        String nombre = lector.pedirTexto("Nombre: ");
        try {
            servicio.registrar(id, nombre);
            formato.exito("Cliente registrado correctamente.");
        } catch (IdDuplicadoException | IllegalArgumentException e) {
            formato.error(e.getMessage());
        }
    }

    private void listar() {
        List<Cliente> elementos = servicio.listar();
        if (elementos.isEmpty()) {
            formato.aviso("No hay clientes registrados.");
            return;
        }
        for (Cliente elemento : elementos) formato.texto(elemento.toString());
    }

    private void buscar() {
        try {
            formato.texto(servicio.buscarPorId(lector.pedirTexto("ID: ")).toString());
        } catch (EntidadNoEncontradaException e) {
            formato.error(e.getMessage());
        }
    }
}
