package edu.ucab.app.console;

import edu.ucab.app.exception.EntidadNoEncontradaException;
import edu.ucab.app.exception.IdDuplicadoException;
import edu.ucab.app.model.Producto;
import edu.ucab.app.service.ProductoService;
import java.io.PrintStream;
import java.util.List;

// Submenú de productos: conserva las operaciones existentes y delega el formato.
public class MenuProductos {
    private final ProductoService servicio;
    private final Lector lector;
    private final FormatoConsola formato;

    public MenuProductos(ProductoService servicio, Lector lector, PrintStream salida) {
        this(servicio, lector, salida, new FormatoConsola(salida, false));
    }

    public MenuProductos(ProductoService servicio, Lector lector, PrintStream salida, FormatoConsola formato) {
        this.servicio = servicio;
        this.lector = lector;
        this.formato = formato;
    }

    public void ejecutar() {
        while (true) {
            formato.titulo("PRODUCTOS");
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
        String descripcion = lector.pedirTexto("Descripción: ");
        String textoPrecio = lector.pedirTexto("Precio: ");
        double precio;
        try {
            precio = Double.parseDouble(textoPrecio.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            formato.error("el precio debe ser un número.");
            return;
        }
        try {
            servicio.registrar(id, descripcion, precio);
            formato.exito("Producto registrado correctamente.");
        } catch (IdDuplicadoException | IllegalArgumentException e) {
            formato.error(e.getMessage());
        }
    }

    private void listar() {
        List<Producto> elementos = servicio.listar();
        if (elementos.isEmpty()) {
            formato.aviso("No hay productos registrados.");
            return;
        }
        for (Producto elemento : elementos) formato.texto(elemento.toString());
    }

    private void buscar() {
        try {
            formato.texto(servicio.buscarPorId(lector.pedirTexto("ID: ")).toString());
        } catch (EntidadNoEncontradaException e) {
            formato.error(e.getMessage());
        }
    }
}
