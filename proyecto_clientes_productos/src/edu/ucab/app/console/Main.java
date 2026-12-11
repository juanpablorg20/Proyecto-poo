package edu.ucab.app.console;

import edu.ucab.app.model.Cliente;
import edu.ucab.app.model.Producto;
import edu.ucab.app.repository.InMemoryRepository;
import edu.ucab.app.repository.IRepository;
import edu.ucab.app.service.ClienteService;
import edu.ucab.app.service.ProductoService;
import edu.ucab.app.service.ConsultaService;
import edu.ucab.app.service.PuertoPedidos;
import java.io.PrintStream;
import java.util.Arrays;
import java.util.Scanner;

/** Punto de composición. Los servicios comparten las mismas instancias. */
public class Main {
    public static void main(String[] args) {
        IRepository<Cliente> repoClientes = new InMemoryRepository<>();
        IRepository<Producto> repoProductos = new InMemoryRepository<>();
        ClienteService clienteService = new ClienteService(repoClientes);
        ProductoService productoService = new ProductoService(repoProductos);

        // Pendiente: construir el adaptador real con los servicios/repositorios del equipo.
        // No se simulan pedidos ni se informa éxito de operaciones inexistentes.
        PuertoPedidos pedidos = null;
        boolean colores = !Arrays.asList(args).contains("--sin-color")
                && (System.console() != null || Arrays.asList(args).contains("--color"));
        try (Scanner scanner = new Scanner(System.in)) {
            ejecutar(clienteService, productoService, pedidos, scanner, System.out, colores);
        }
    }

    public static void ejecutar(ClienteService clientes, ProductoService productos,
                                PuertoPedidos pedidos, Scanner scanner,
                                PrintStream salida, boolean colores) {
        Lector lector = new Lector(scanner, salida);
        FormatoConsola formato = new FormatoConsola(salida, colores);
        MenuClientes menuClientes = new MenuClientes(clientes, lector, salida, formato);
        MenuProductos menuProductos = new MenuProductos(productos, lector, salida, formato);
        ConsultaService consultas = pedidos == null ? null : new ConsultaService(pedidos, clientes);
        MenuPedidos menuPedidos = new MenuPedidos(pedidos, lector, formato);
        MenuConsultas menuConsultas = new MenuConsultas(consultas, lector, formato);
        new Consola(menuClientes, menuProductos, menuPedidos, menuConsultas, lector, formato).ejecutar();
    }
}
