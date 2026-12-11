package edu.ucab.app.console;

import edu.ucab.app.exception.IdentificadorDuplicadoException;
import edu.ucab.app.model.Cliente;
import edu.ucab.app.model.EstadoPedido;
import edu.ucab.app.model.ItemPedido;
import edu.ucab.app.model.Producto;
import edu.ucab.app.repository.ClienteRepository;
import edu.ucab.app.repository.ProductoRepository;

public class Main {
    public static void main(String[] args) {
        System.out.println("pruebas de model y repository");
        System.out.println();

        // 1. Crear los repositorios en memoria con capacidad para 10 registros
        ClienteRepository clienteRepo = new ClienteRepository(10);
        ProductoRepository productoRepo = new ProductoRepository(10);


        // PRUEBA 1: CLIENTES Y CONTROL DE DUPLICADOS
        System.out.println("1. Probando Clientes y Repositorio Genérico");
        try {
            Cliente c1 = new Cliente("C-01", "Ana Gómez", "Altamira, Caracas");
            Cliente c2 = new Cliente("C-02", "Luis Torres", "El Rosal, Caracas");

            clienteRepo.guardar(c1);
            clienteRepo.guardar(c2);
            System.out.println("clientes guardados correctamente.");
            System.out.println();
            // Intentar guardar un cliente con ID repetido
            Cliente cRepetido = new Cliente("C-01", "Pedro Pérez", "Chacao");
            clienteRepo.guardar(cRepetido);
            System.out.println();

        } catch (IdentificadorDuplicadoException e) {
            System.out.println("[ok - error capturado] " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println("[ok - dato inválido] " + e.getMessage());
        }

        // Listar clientes guardados usando el ciclo for tradicional
        System.out.println("listado actual de clientes (" + clienteRepo.getCantidadRegistros() + "):");
        for (int i = 0; i < clienteRepo.getCantidadRegistros(); i++) {
            Cliente temp = clienteRepo.obtenerEnPosicion(i);
            System.out.println("  -> " + temp.toString());
        }
        System.out.println();
        // PRUEBA 2: PRODUCTOS, PRECIOS INVÁLIDOS Y DUPLICADOS
        System.out.println(" 2. Probando Productos y Validaciones ---");
        try {
            Producto p1 = new Producto("P-01", "Monitor 24 pulgadas", 150.0);
            Producto p2 = new Producto("P-02", "Teclado USB", 20.0);

            productoRepo.guardar(p1);
            productoRepo.guardar(p2);
            System.out.println("productos guardados correctamente.");

            // Intentar crear producto con precio menor o igual a cero
            Producto pPrecioMalo = new Producto("P-03", "Cable HDMI", -5.0);
            productoRepo.guardar(pPrecioMalo);

        } catch (IdentificadorDuplicadoException e) {
            System.out.println("[ok - error capturado] " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println("[ok - dato inválido] " + e.getMessage());
        }

        // Intentar guardar producto duplicado
        try {
            Producto pDuplicado = new Producto("P-02", "Otro Teclado", 30.0);
            productoRepo.guardar(pDuplicado);
        } catch (IdentificadorDuplicadoException e) {
            System.out.println("[ok - error capturado] " + e.getMessage());
        }

        // PRUEBA 3: BUSCAR PRODUCTOS Y CREAR ITEM PEDIDO

        System.out.println("\n--- 3. Probando ItemPedido y Cálculo de Subtotal ---");
        Producto encontrado = productoRepo.buscarPorId("P-01");
        if (encontrado != null) {
            ItemPedido item = new ItemPedido(encontrado, 3);
            System.out.println("Ítem creado: " + item.toString());
            System.out.println("Subtotal calculado: " + item.calcularSubtotal());
            System.out.println();
        }

        // PRUEBA 4: ESTADOS DEL PEDIDO
        System.out.println(" 4. probando EstadoPedido");
        EstadoPedido estado = new EstadoPedido();
        System.out.println("estado inicial: " + estado.getEstadoActual());

        estado.setEstadoActual(EstadoPedido.Confirmado);
        System.out.println("nuevo estado: " + estado.getEstadoActual());

        estado.setEstadoActual(EstadoPedido.Procesado);
        System.out.println("estado final: " + estado.getEstadoActual());

        // Probar un estado inventado
        try {
            estado.setEstadoActual("en camino");
        } catch (IllegalArgumentException e) {
            System.out.println("[ok - error capturado] " + e.getMessage());
        }
        System.out.println();
        System.out.println("Fin de las pruebas");
    }
}