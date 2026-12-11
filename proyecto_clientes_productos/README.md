# Sistema de Gestión de Pedidos y Entregas

Proyecto final de Programación Orientada a Objetos (UCAB). Aplicación Java de consola, con persistencia únicamente en memoria.

## Estado de la integración

- Clientes y productos: módulos existentes, funcionales (FR-01 y FR-02).
- Consola: menú ampliado, formato ANSI opcional, manejo de errores y punto de composición.
- Consultas de pedidos (FR-12): servicio implementado contra un contrato de lectura, probado con un doble de prueba.
- Pedidos, sus estados, modalidades y cálculos (FR-03 a FR-11): implementados en `model/` (`Pedido`, `LineaPedido`, `EstadoPedido`, modalidades) y `service/PedidoService`, conectados en `Main`.

## Requisitos

JDK 17 o superior (`javac -version`). No se necesitan dependencias externas.
Ejecutar los comandos desde `proyecto_clientes_productos/`.

## Estructura

```text
src/edu/ucab/app/
├── model/        Entidades, validaciones, Pedido y modalidades de entrega
├── repository/   IRepository<T>, InMemoryRepository<T>
├── service/      Servicios de clientes, productos, pedidos y consultas; contratos de pedidos
├── exception/    Excepciones verificadas de negocio
└── console/      Main, Consola, submenús, Lector, FormatoConsola
test/edu/ucab/app/ Pruebas funcionales, PruebasJuan y PruebasPedidos
```

## Compilar y ejecutar (Linux / macOS)

```bash
mkdir -p out
javac --release 17 -encoding UTF-8 -d out $(find src -name '*.java')
java -cp out edu.ucab.app.console.Main
```

## Compilar y ejecutar (Windows PowerShell)

```powershell
New-Item -ItemType Directory -Force out | Out-Null
javac --release 17 -encoding UTF-8 -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp out edu.ucab.app.console.Main
```

Usar `--sin-color` después de `Main` para desactivar los colores; `--color` para forzarlos en una terminal compatible. En Windows, `chcp 65001` puede ayudar con los acentos.

## Pruebas funcionales

Linux / macOS:

```bash
javac --release 17 -encoding UTF-8 -d out $(find src test -name '*.java')
java -cp out edu.ucab.app.PruebasFuncionales
java -cp out edu.ucab.app.PruebasJuan
java -cp out edu.ucab.app.PruebasPedidos
```

Windows PowerShell:

```powershell
javac --release 17 -encoding UTF-8 -d out (Get-ChildItem -Path src,test -Recurse -Filter *.java).FullName
java -cp out edu.ucab.app.PruebasFuncionales
java -cp out edu.ucab.app.PruebasJuan
java -cp out edu.ucab.app.PruebasPedidos
```

Las pruebas deben finalizar con cero falladas. Sobre la base `767bd425`, se verificaron 29 pruebas existentes y 13 de `PruebasJuan` (42 en total). `PruebasJuan` utiliza un doble en memoria exclusivamente de pruebas: no sustituye las pruebas del dominio real. `PruebasPedidos` agrega 17 pruebas del dominio real de pedidos (59 en total).

## Diseño e integración

- [Contrato de integración de pedidos](docs/integracion-pedidos.md).
- [Estrategia de manejo de excepciones](docs/manejo-excepciones.md).
- [Diseño de pedidos y modalidades: diagrama de clases, patrón y SOLID](docs/diseno-pedidos.md).

La consola se encarga de entrada/salida y los servicios de las operaciones de negocio (SRP). La consola depende del contrato `PuertoPedidos` y no de una implementación concreta; las consultas dependen solo de `FuentePedidos` (DIP e ISP). El repositorio genérico existente se conserva. Las modalidades de entrega usan el patrón Strategy; ver [diseno-pedidos.md](docs/diseno-pedidos.md).
