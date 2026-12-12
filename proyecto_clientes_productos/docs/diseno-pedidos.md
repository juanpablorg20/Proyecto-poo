# Diseño del módulo de pedidos y modalidades de entrega

Este documento describe lo implementado en `model/` (pedido y modalidades) y `service/` (`PedidoService`). Los diagramas reflejan el código actual. Se muestran como imagen (`img/`) para que se vean en cualquier visor; debajo de cada uno está su código Mermaid por si hay que actualizarlo.

## Reglas implementadas

| Requisito | Regla | Dónde vive |
| --- | --- | --- |
| FR-03 | Un pedido se crea solo para un cliente registrado, con ID único, en estado `CREADO` | `PedidoService.crear` |
| FR-04 | Agregar un producto registrado con cantidad > 0; no se repite el producto | `Pedido.agregarProducto` |
| FR-05 | Quitar un producto que esté en el pedido | `Pedido.eliminarProducto` |
| FR-06 | Subtotal = Σ precio × cantidad (0 si está vacío) | `Pedido.calcularSubtotal` |
| FR-07 | Modalidad `RETIRO`, `ESTANDAR` o `EXPRESS` (sin distinguir mayúsculas) | `CatalogoModalidades` + `Pedido.seleccionarModalidad` |
| FR-08 | Total = subtotal + costo de la modalidad | `Pedido.calcularTotal` |
| FR-09 | Confirmar: solo desde `CREADO`, con productos y modalidad | `Pedido.confirmar` |
| FR-10 | Procesar: solo desde `CONFIRMADO` | `Pedido.procesar` |
| FR-11 | Cancelar: solo desde `CREADO` | `Pedido.cancelar` |
| — | Productos y modalidad solo se modifican en `CREADO` | `EstadoPedido.permiteModificar` |

Costos de entrega:

| Modalidad | Clase | Costo |
| --- | --- | --- |
| `RETIRO` | `RetiroEnTienda` | 0 |
| `ESTANDAR` | `EntregaEstandar` | 5 fijo |
| `EXPRESS` | `EntregaExpress` | 10 + 5 % del subtotal |

El costo se calcula en el momento: si se agregan o quitan productos, el costo express y el total se actualizan solos. Mientras no haya modalidad, costo y total son `null` (la consola muestra "No disponible").

Transiciones de estado:

![Diagrama de estados del pedido](img/diagrama-estados.png)

<details>
<summary>Código Mermaid del diagrama de estados</summary>

```mermaid
stateDiagram-v2
    [*] --> CREADO
    CREADO --> CONFIRMADO : confirmar()\n(con productos y modalidad)
    CREADO --> CANCELADO : cancelar()
    CONFIRMADO --> PROCESADO : procesar()
    PROCESADO --> [*]
    CANCELADO --> [*]
```

</details>

## Diagrama de clases

![Diagrama de clases](img/diagrama-clases.png)

<details>
<summary>Código Mermaid del diagrama de clases</summary>

```mermaid
classDiagram
    direction LR

    class Identificable {
        <<interface>>
        +getId() String
    }

    class Cliente
    class Producto {
        +getPrecio() double
    }

    class Pedido {
        -String id
        -Cliente cliente
        -Map~String, LineaPedido~ lineas
        -EstadoPedido estado
        -ModalidadEntrega modalidad
        +agregarProducto(Producto, int) void
        +eliminarProducto(String) void
        +seleccionarModalidad(ModalidadEntrega) void
        +calcularSubtotal() double
        +calcularCostoEntrega() Double
        +calcularTotal() Double
        +confirmar() void
        +procesar() void
        +cancelar() void
        +getLineas() List~LineaPedido~
    }

    class LineaPedido {
        -Producto producto
        -int cantidad
        +calcularSubtotal() double
    }

    class EstadoPedido {
        <<enumeration>>
        CREADO
        CONFIRMADO
        PROCESADO
        CANCELADO
        +permiteModificar() boolean
        +puedePasarA(EstadoPedido) boolean
    }

    class ModalidadEntrega {
        <<interface>>
        +getNombre() String
        +calcularCosto(double subtotal) double
    }

    class ModalidadEntregaBase {
        <<abstract>>
        -String nombre
        +calcularCosto(double subtotal) double
        #costoPara(double subtotal)* double
    }

    class RetiroEnTienda
    class EntregaEstandar {
        +COSTO_FIJO = 5
    }
    class EntregaExpress {
        +COSTO_FIJO = 10
        +PORCENTAJE = 0.05
    }

    class CatalogoModalidades {
        -Map~String, ModalidadEntrega~ modalidades
        +porDefecto()$ CatalogoModalidades
        +registrar(ModalidadEntrega) void
        +obtener(String) ModalidadEntrega
        +nombres() List~String~
    }

    class ServicioBase~T~ {
        <<abstract>>
        #guardarSiNoExiste(T) void
        +buscarPorId(String) T
        +listar() List~T~
    }

    class FuentePedidos {
        <<interface>>
        +listarPedidos() List~PedidoVista~
    }

    class PuertoPedidos {
        <<interface>>
        +crear(String, String) void
        +agregarProducto(String, String, int) void
        +eliminarProducto(String, String) void
        +seleccionarEntrega(String, String) void
        +confirmar(String) void
        +procesar(String) void
        +cancelar(String) void
    }

    class PedidoService {
        -ClienteService clientes
        -ProductoService productos
        -CatalogoModalidades modalidades
        +calcularSubtotal(String) double
        +calcularTotal(String) Double
        +modalidadesDisponibles() List~String~
    }

    class IRepository~T~ {
        <<interface>>
    }

    Identificable <|.. Cliente
    Identificable <|.. Producto
    Identificable <|.. Pedido

    Pedido "1" *-- "0..*" LineaPedido : contiene
    LineaPedido "*" --> "1" Producto
    Pedido "*" --> "1" Cliente : pertenece a
    Pedido --> EstadoPedido
    Pedido "*" o-- "0..1" ModalidadEntrega : usa

    ModalidadEntrega <|.. ModalidadEntregaBase
    ModalidadEntregaBase <|-- RetiroEnTienda
    ModalidadEntregaBase <|-- EntregaEstandar
    ModalidadEntregaBase <|-- EntregaExpress
    CatalogoModalidades o-- "1..*" ModalidadEntrega

    FuentePedidos <|-- PuertoPedidos
    PuertoPedidos <|.. PedidoService
    ServicioBase <|-- PedidoService
    ServicioBase --> IRepository : usa
    PedidoService --> ClienteService
    PedidoService --> ProductoService
    PedidoService --> CatalogoModalidades
```

</details>

`ClienteService` y `ProductoService` también heredan de `ServicioBase`; se omiten esas flechas para no recargar el diagrama.

## Patrón de diseño: Strategy (con un registro tipo Factory)

**Problema.** Cada modalidad calcula su costo de forma distinta y el enunciado pide que se puedan agregar modalidades nuevas. Con un `if`/`switch` dentro de `Pedido`, cada modalidad nueva obligaría a modificar el pedido.

**Solución.**

- **Strategy:** `ModalidadEntrega` es la estrategia. `RetiroEnTienda`, `EntregaEstandar` y `EntregaExpress` son estrategias concretas. `Pedido` (el contexto) guarda una referencia a la interfaz y llama a `calcularCosto(subtotal)` sin saber cuál es.
- **Template Method (de apoyo):** `ModalidadEntregaBase.calcularCosto` es `final`, valida el subtotal y delega la fórmula al método abstracto `costoPara`. Así ninguna modalidad olvida validar.
- **Registro / Factory simple:** `CatalogoModalidades` convierte el texto del usuario (`"express"`) en la estrategia. Es el único lugar que conoce los nombres; `PedidoService` solo le pide `obtener(nombre)`.

**Cómo agregar una modalidad nueva** (por ejemplo, entrega nocturna con costo 7):

```java
public class EntregaNocturna extends ModalidadEntregaBase {
    public EntregaNocturna() { super("NOCTURNA"); }
    @Override protected double costoPara(double subtotal) { return 7; }
}

CatalogoModalidades catalogo = CatalogoModalidades.porDefecto();
catalogo.registrar(new EntregaNocturna());
new PedidoService(repoPedidos, clienteService, productoService, catalogo);
```

No se toca `Pedido` ni `PedidoService`. La prueba "Modalidades: extensible sin tocar Pedido (OCP)" de `PruebasPedidos` lo comprueba.

## Herencia e interfaces

| Elemento | Tipo | Para qué |
| --- | --- | --- |
| `ModalidadEntrega` | Interfaz | Contrato común de todas las modalidades (polimorfismo) |
| `ModalidadEntregaBase` | Clase abstracta | Código compartido: nombre y validación del subtotal |
| `RetiroEnTienda`, `EntregaEstandar`, `EntregaExpress` | Herencia | Cada una sobrescribe solo `costoPara` |
| `Pedido implements Identificable` | Interfaz | Permite guardarlo en el `IRepository<T>` genérico existente |
| `PedidoService extends ServicioBase<Pedido>` | Herencia | Reutiliza `guardarSiNoExiste`, `buscarPorId` y `listar` (sin repetir código) |
| `PedidoService implements PuertoPedidos` | Interfaz | Se conecta directo a la consola y a `ConsultaService` sin adaptador extra |
| `EstadoPedido` | Enum | Estados cerrados con sus reglas de transición |

**Composición vs. agregación:** `Pedido` *compone* sus `LineaPedido` (se crean y mueren con él) y *usa* una `ModalidadEntrega` compartida (la misma instancia sirve a muchos pedidos).

## Principios SOLID

- **S – Responsabilidad única.** `Pedido` cuida sus reglas y cálculos; `LineaPedido` el subtotal de una línea; cada modalidad su costo; `CatalogoModalidades` traducir nombres; `PedidoService` buscar entidades y coordinar; la consola solo lee y muestra.
- **O – Abierto/cerrado.** Una modalidad nueva es una clase nueva registrada en el catálogo; `Pedido` y `PedidoService` no cambian.
- **L – Sustitución de Liskov.** Cualquier `ModalidadEntrega` puede ponerse en un `Pedido` y el total sigue siendo `subtotal + calcularCosto(subtotal)`. Ninguna subclase cambia el contrato: todas reciben un subtotal ≥ 0 y devuelven un costo.
- **I – Segregación de interfaces.** `ConsultaService` depende solo de `FuentePedidos` (lectura); la consola de `PuertoPedidos` (comandos). `ModalidadEntrega` tiene solo dos métodos.
- **D – Inversión de dependencias.** `Pedido` depende de la abstracción `ModalidadEntrega`, no de clases concretas. `PedidoService` recibe `IRepository<Pedido>` y el catálogo por el constructor; `Main` es el único lugar que arma las piezas.

## Integridad ante errores

Cada operación de `Pedido` valida antes de modificar. Si lanza una excepción, el pedido queda igual que antes (por ejemplo, una modalidad inválida conserva la anterior; un producto repetido no altera la cantidad). `getLineas()` devuelve una lista inmodificable, así nadie altera el pedido desde fuera.

## Pruebas

`test/edu/ucab/app/PruebasPedidos.java` contiene 17 pruebas sobre el dominio real: costos de cada modalidad, catálogo y extensión, creación, productos, cálculos, transiciones permitidas y prohibidas, e integración con `ConsultaService`.
