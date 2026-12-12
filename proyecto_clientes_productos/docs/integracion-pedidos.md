# Contrato de integración de pedidos (propuesta)

Este contrato permite desarrollar y probar la consola y las consultas sin inventar el dominio de los compañeros. No crea otro repositorio de pedidos ni reemplaza sus reglas. Debe validarse con el equipo antes de conectar el módulo.

## Firmas

`PuertoPedidos extends FuentePedidos`:

| Método | Responsabilidad del módulo real |
| --- | --- |
| `crear(String idPedido, String idCliente)` | FR-03 |
| `agregarProducto(String idPedido, String idProducto, int cantidad)` | FR-04 |
| `eliminarProducto(String idPedido, String idProducto)` | FR-05 |
| `seleccionarEntrega(String idPedido, String modalidad)` | FR-07 |
| `confirmar(String idPedido)` | FR-09 |
| `procesar(String idPedido)` | FR-10 |
| `cancelar(String idPedido)` | FR-11 |
| `listarPedidos()` | Proyectar la información actual del repositorio a `List<PedidoVista>` |

Todos pueden declarar `throws ReglaNegocioException`. Los identificadores son `String`, como en clientes y productos. Se propone que el adaptador acepte `RETIRO`, `ESTANDAR` y `EXPRESS` (normalizar mayúsculas/minúsculas si procede). Los estados de la proyección deben ser `CREADO`, `CONFIRMADO`, `PROCESADO` o `CANCELADO`.

## Cómo conectar el servicio real

1. Implementar un adaptador que implemente `PuertoPedidos`, delegando cada comando al servicio de pedidos que desarrolla el equipo. El adaptador no vuelve a aplicar reglas de negocio.
2. Construir `PedidoVista` para cada pedido a partir del almacén real, con su ID, ID de cliente, estado, detalle de productos (textos con ID/descripcion y cantidad), modalidad y valores monetarios calculados por el dominio. Si aún no hay modalidad, `modalidad`, `costoEntrega` y `total` pueden ser `null`; la consola los presenta como no disponibles. Subtotal de un pedido vacío: 0. No recalcular importes en el adaptador.
3. `listarPedidos()` debe realizar una lectura vigente, sin escribir, y proyectar datos a objetos nuevos e inmutables. No guardar una copia desactualizada de los pedidos.
4. En `Main.main`, sustituir `PuertoPedidos pedidos = null;` por la instancia del adaptador real. Utilizar los mismos `clienteService` y `productoService` y una única instancia del repositorio de pedidos. No crear un segundo almacén para consultas.
5. Ejecutar las pruebas existentes, `PruebasJuan` y las pruebas funcionales del dominio real; verificar FR-03 a FR-12 de extremo a extremo.

## Consultas

`ConsultaService` usa `FuentePedidos` para recuperar proyecciones vigentes, y `ClienteService` para verificar que el cliente exista. Devuelve listas inmodificables y objetos `PedidoVista` inmutables, con copia defensiva de productos. ID inexistente o cliente inexistente: `EntidadNoEncontradaException`; cliente existente sin pedidos o estado válido sin coincidencias: lista vacía. Filtro de estado desconocido: `IllegalArgumentException`.

Los métodos de consulta son `buscarPorId`, `listarTodos`, `buscarPorCliente` y `buscarPorEstado`. No ofrecen métodos de modificación. La proyección evita exponer directamente pedidos mutables. Las operaciones de escritura son responsabilidad del módulo real.

## Límite actual

`PedidoService` implementa `PuertoPedidos` directamente y `Main` ya lo construye con los mismos servicios de clientes y productos y un único repositorio de pedidos. Las reglas del dominio se prueban en `PruebasPedidos`; el doble de `PruebasJuan` se conserva para probar la consola de forma aislada.
