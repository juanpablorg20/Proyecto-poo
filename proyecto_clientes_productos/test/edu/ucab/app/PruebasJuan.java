package edu.ucab.app;

import edu.ucab.app.console.Main;
import edu.ucab.app.exception.*;
import edu.ucab.app.model.Cliente;
import edu.ucab.app.model.Producto;
import edu.ucab.app.repository.InMemoryRepository;
import edu.ucab.app.service.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/** Pruebas del módulo de Juan; el doble de pedidos no es código de producción. */
public class PruebasJuan {
    private static int pasadas, falladas;
    interface Accion { void ejecutar() throws Exception; }

    private static void prueba(String nombre, Accion accion) {
        try { accion.ejecutar(); pasadas++; System.out.println("OK: " + nombre); }
        catch (Exception | AssertionError e) { falladas++; System.out.println("FALLA: " + nombre + " - " + e); }
    }
    private static void afirma(boolean ok, String mensaje) {
        if (!ok) throw new AssertionError(mensaje);
    }
    private static void lanza(Class<? extends Exception> tipo, Accion accion) throws Exception {
        try { accion.ejecutar(); }
        catch (Exception e) {
            if (tipo.isInstance(e)) return;
            throw new AssertionError("Excepción inesperada: " + e);
        }
        throw new AssertionError("No se lanzó " + tipo.getSimpleName());
    }
    private static ClienteService clientes() throws Exception {
        ClienteService s = new ClienteService(new InMemoryRepository<Cliente>());
        s.registrar("C1", "Ana"); s.registrar("C2", "Luis"); s.registrar("C3", "Eva");
        return s;
    }
    private static PedidoVista vista(String id, String cliente, String estado) {
        return new PedidoVista(id, cliente, estado, List.of("P1 x 2"), "ESTANDAR", 10, 5.0, 15.0);
    }
    private static class DoblePedidos implements PuertoPedidos {
        final List<PedidoVista> datos = new ArrayList<>(List.of(vista("A", "C1", "CREADO"),
                vista("B", "C2", "CONFIRMADO"), vista("C", "C1", "CANCELADO")));
        final List<String> llamadas = new ArrayList<>();
        public List<PedidoVista> listarPedidos() { return datos; }
        public void crear(String p, String c) { llamadas.add("crear:" + p + ":" + c); }
        public void agregarProducto(String p, String prod, int n) { llamadas.add("agregar:" + p + ":" + prod + ":" + n); }
        public void eliminarProducto(String p, String prod) { llamadas.add("eliminar:" + p + ":" + prod); }
        public void seleccionarEntrega(String p, String m) { llamadas.add("entrega:" + p + ":" + m); }
        public void confirmar(String p) throws ReglaNegocioException { throw new PedidoVacioException(p); }
        public void procesar(String p) { llamadas.add("procesar:" + p); }
        public void cancelar(String p) { llamadas.add("cancelar:" + p); }
    }
    private static String consola(ClienteService cs, PuertoPedidos puerto, String guion, boolean colores) {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try (Scanner scanner = new Scanner(guion); PrintStream salida = new PrintStream(buffer, true, StandardCharsets.UTF_8)) {
            Main.ejecutar(cs, new ProductoService(new InMemoryRepository<Producto>()), puerto, scanner, salida, colores);
        }
        return buffer.toString(StandardCharsets.UTF_8);
    }
    public static void main(String[] args) {
        prueba("FR-12: búsqueda por ID, incluso con espacios", () -> {
            ConsultaService s = new ConsultaService(new DoblePedidos(), clientes());
            afirma(s.buscarPorId(" A ").getId().equals("A"), "ID");
        });
        prueba("FR-12: pedido inexistente", () -> {
            ConsultaService s = new ConsultaService(new DoblePedidos(), clientes());
            lanza(EntidadNoEncontradaException.class, () -> s.buscarPorId("X"));
        });
        prueba("FR-12: listar todos y consultar por cliente", () -> {
            ConsultaService s = new ConsultaService(new DoblePedidos(), clientes());
            afirma(s.listarTodos().size() == 3, "todos");
            afirma(s.buscarPorCliente(" C1 ").size() == 2, "cliente");
            afirma(s.buscarPorCliente("C3").isEmpty(), "cliente sin pedidos");
            lanza(EntidadNoEncontradaException.class, () -> s.buscarPorCliente("X"));
        });
        prueba("FR-12: consultar por estado y rechazar filtro desconocido", () -> {
            ConsultaService s = new ConsultaService(new DoblePedidos(), clientes());
            afirma(s.buscarPorEstado(" confirmado ").get(0).getId().equals("B"), "filtro");
            afirma(s.buscarPorEstado("PROCESADO").isEmpty(), "sin resultados");
            lanza(IllegalArgumentException.class, () -> s.buscarPorEstado("OTRO"));
        });
        prueba("FR-12: listas y elementos no modificables; consultas vigentes", () -> {
            DoblePedidos d = new DoblePedidos(); ConsultaService s = new ConsultaService(d, clientes());
            List<PedidoVista> antes = s.listarTodos();
            lanza(UnsupportedOperationException.class, antes::clear);
            lanza(UnsupportedOperationException.class, () -> antes.get(0).getProductos().clear());
            d.datos.add(vista("D", "C2", "PROCESADO"));
            afirma(antes.size() == 3 && s.listarTodos().size() == 4, "foto y estado vigente");
            s.buscarPorCliente("C2"); s.buscarPorEstado("CREADO"); s.buscarPorId("A");
            afirma(d.llamadas.isEmpty() && d.datos.size() == 4, "no hubo escrituras");
        });
        prueba("La proyección copia la lista de productos", () -> {
            List<String> lista = new ArrayList<>(List.of("P1"));
            PedidoVista v = new PedidoVista("A", "C1", "CREADO", lista, null, 10, null, null);
            lista.clear(); afirma(v.getProductos().size() == 1, "copia defensiva");
        });
        prueba("Consola: las cuatro consultas, error recuperable y salida", () -> {
            String t = consola(clientes(), new DoblePedidos(), "4\n1\nX\n1\nA\n2\n3\nC1\n4\nCONFIRMADO\n5\n5\n", false);
            afirma(t.contains("no existe") && t.contains("Pedido A") && t.contains("Pedido B") && t.contains("Pedido C") && t.contains("Hasta luego"), "flujo de consultas");
            afirma(!t.contains("\u001B"), "sin ANSI");
        });
        prueba("Consola: delega comandos, rechaza formato inválido y captura excepción", () -> {
            DoblePedidos d = new DoblePedidos();
            String guion = String.join("\n", "3", "1", "D", "C1", "2", "D", "P1", "abc", "2", "D", "P1", "2", "3", "D", "P1", "4", "D", "EXPRESS", "5", "D", "6", "D", "7", "D", "8", "5") + "\n";
            String t = consola(clientes(), d, guion, true);
            afirma(d.llamadas.equals(List.of("crear:D:C1", "agregar:D:P1:2", "eliminar:D:P1", "entrega:D:EXPRESS", "procesar:D", "cancelar:D")), "delegación de los comandos");
            afirma(t.contains("número entero") && t.contains("está vacío") && t.contains("Hasta luego") && t.contains("\u001B["), "robustez y ANSI");
        });
        prueba("Sin módulo de pedidos: no simula éxito y sigue funcionando", () -> {
            String t = consola(clientes(), null, "3\n4\n1\n2\n4\n5\n", false);
            afirma(t.contains("pendiente de integración") && t.contains("pendientes de integración") && t.contains("Ana") && t.contains("Hasta luego"), "modo parcial");
        });
        prueba("Fin de entrada en mitad de un comando: no modifica y sale", () -> {
            DoblePedidos d = new DoblePedidos();
            String t = consola(clientes(), d, "3\n1\nD\n", false);
            afirma(d.llamadas.isEmpty() && t.contains("Hasta luego"), "EOF");
        });
        prueba("Excepciones nuevas conservan la jerarquía y mensajes", () -> {
            List<ReglaNegocioException> errores = List.of(new PedidoVacioException("A"),
                new OperacionPedidoNoPermitidaException("cancelar", "A", "CONFIRMADO"),
                new ProductoRepetidoException("P1", "A"), new ProductoNoIncluidoException("P1", "A"),
                new CantidadInvalidaException(0), new ModalidadEntregaInvalidaException("OTRA"));
            for (ReglaNegocioException e : errores) afirma(!e.getMessage().isBlank(), "mensaje");
        });
        prueba("Consola: una opción negativa no se confunde con fin de entrada", () -> {
            String t = consola(clientes(), null, "-1\n1\n2\n4\n5\n", false);
            afirma(t.contains("Opción inválida") && t.contains("Ana") && t.contains("Hasta luego"), "opción negativa recuperable");
        });
        prueba("Consola: el EOF a mitad del registro no guarda un cliente incompleto", () -> {
            ClienteService cs = clientes();
            String t = consola(cs, null, "1\n1\nC4\n", false);
            afirma(!cs.existe("C4") && t.contains("Hasta luego"), "registro incompleto");
        });
        System.out.println("Resultado: " + pasadas + " pasadas, " + falladas + " falladas");
        if (falladas > 0) System.exit(1);
    }
}
