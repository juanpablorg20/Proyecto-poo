# Estrategia de manejo de excepciones

## Jerarquía

Se conserva `ReglaNegocioException extends Exception` (excepción verificada). Se reutilizan `IdDuplicadoException` y `EntidadNoEncontradaException` para cualquier entidad, incluidos los pedidos. Las nuevas especializaciones propuestas son:

| Excepción | Situación | Lugar de lanzamiento |
| --- | --- | --- |
| `IdDuplicadoException` | Identificador repetido | Servicio |
| `EntidadNoEncontradaException` | Cliente, producto o pedido inexistente | Servicio / consulta |
| `PedidoVacioException` | Confirmar un pedido vacío | Dominio o servicio de pedidos |
| `OperacionPedidoNoPermitidaException` | Transición o modificación no permitida por el estado | Dominio o servicio de pedidos |
| `ProductoRepetidoException` | Producto ya agregado | Dominio o servicio de pedidos |
| `ProductoNoIncluidoException` | Retirar producto ausente | Dominio o servicio de pedidos |
| `CantidadInvalidaException` | Cantidad no positiva | Dominio o servicio de pedidos |
| `ModalidadEntregaInvalidaException` | Modalidad desconocida o requerida ausente | Dominio o servicio de pedidos |
| `IllegalArgumentException` | Datos inválidos (precio, campos vacíos, filtro desconocido) | Validaciones / servicio / entrada según el caso |
| `NumberFormatException` | Entrada numérica mal formada | Lectura de consola |

Las nuevas excepciones quedan disponibles para que el equipo las utilice en el dominio real. No se afirma que el dominio pendiente ya las lance. Los constructores existentes se conservan.

## Flujo

1. La consola lee y convierte la entrada; los errores de formato se informan sin llamar a la operación con datos incompletos.
2. El servicio/dominio comprueba las reglas antes de modificar datos. Ante una infracción, lanza una excepción con mensaje descriptivo.
3. El submenú captura `ReglaNegocioException` o `IllegalArgumentException`, muestra el error y vuelve a ofrecer las opciones. Una entrada no numérica no cierra la aplicación.
4. Al agotarse la entrada se sale del menú y del programa de forma normal. No se captura indiscriminadamente `Throwable` ni se ocultan errores de programación inesperados.

## Decisiones

Las excepciones verificadas representan infracciones de negocio que el consumidor debe gestionar explícitamente; los argumentos inválidos mantienen la convención del módulo existente. La consola presenta errores sin duplicar reglas de negocio (SRP). `FormatoConsola` centraliza los colores y los mensajes, facilitando cambios de presentación sin tocar los servicios.

La estrategia protege ante errores recuperables (NFR-09). La garantía de no alterar el estado ante operaciones fallidas deberá comprobarse también con las pruebas del dominio real.
