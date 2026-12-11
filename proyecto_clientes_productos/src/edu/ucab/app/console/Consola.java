package edu.ucab.app.console;

import java.io.PrintStream;

/** Menú principal. Conserva el constructor original para las pruebas del equipo. */
public class Consola {
    private final MenuClientes menuClientes;
    private final MenuProductos menuProductos;
    private final MenuPedidos menuPedidos;
    private final MenuConsultas menuConsultas;
    private final Lector lector;
    private final FormatoConsola formato;
    private final boolean ampliada;

    public Consola(MenuClientes menuClientes, MenuProductos menuProductos,
                   Lector lector, PrintStream salida) {
        this(menuClientes, menuProductos, null, null, lector,
                new FormatoConsola(salida, false));
    }

    public Consola(MenuClientes menuClientes, MenuProductos menuProductos,
                   MenuPedidos menuPedidos, MenuConsultas menuConsultas,
                   Lector lector, FormatoConsola formato) {
        this.menuClientes = menuClientes;
        this.menuProductos = menuProductos;
        this.menuPedidos = menuPedidos;
        this.menuConsultas = menuConsultas;
        this.lector = lector;
        this.formato = formato;
        this.ampliada = menuPedidos != null && menuConsultas != null;
    }

    public void ejecutar() {
        boolean salir = false;
        while (!salir) {
            formato.titulo("MENÚ PRINCIPAL");
            formato.texto("1. Clientes");
            formato.texto("2. Productos");
            if (ampliada) {
                formato.texto("3. Pedidos");
                formato.texto("4. Consultas");
                formato.texto("5. Salir");
            } else formato.texto("3. Salir");
            int opcion = lector.leerOpcion();
            switch (opcion) {
                case 1: menuClientes.ejecutar(); break;
                case 2: menuProductos.ejecutar(); break;
                case 3:
                    if (ampliada) menuPedidos.ejecutar(); else salir = true;
                    break;
                case 4:
                    if (ampliada) menuConsultas.ejecutar(); else formato.aviso("Opción inválida.");
                    break;
                case 5:
                    if (ampliada) salir = true; else formato.aviso("Opción inválida.");
                    break;
                case Lector.FIN_ENTRADA: salir = true; break;
                default: formato.aviso("Opción inválida.");
            }
        }
        formato.texto("Hasta luego.");
    }
}
