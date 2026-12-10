# Guía de exposición — POC Semana 2: Tienda + Medios de Pago

## Qué se construyó y cómo se ejecuta

- **Backend:** Spring Boot, Java 17, Maven, todo en memoria (`backend/`).
- **Frontend:** Angular 21, standalone + signals (`frontend/`).
- **Flujo único:** registrar cliente → ver productos → comprar eligiendo medio de pago obligatorio.
- **Medios de pago:** `TARJETA` (+3% recargo), `EFECTIVO` (sin recargo), `TRANSFERENCIA` (-5% descuento), `BILLETERA` (valida saldo).

```bash
cd backend
mvn spring-boot:run

cd frontend
npm install
npm start
```

Abrir `http://localhost:4200`. El frontend usa `proxy.conf.json` para `/api` → `http://localhost:8080`.

## Guion de demo (las 3 reglas fallan)

1. Registrar a **Ana** (`ana@sofka.com`, saldo inicial `50000`).
2. Comprar **2 Audífonos** (stock inicial 1), descuento `0.5`, medio **TRANSFERENCIA**.
   - El stock queda en **-1** (regla de stock rota).
   - Mensaje: `Tarjeta: Compra exitosa por transferencia, su saldo actual es -122570.0`.
   - Se cobró como tarjeta (+3%) en vez de transferencia (-5%), y el saldo quedó **negativo**.
   - `totalCobrado = 119000` vs `totalCalculado = 190400`: el descuento del 50% no se topó al 20%.
3. Comprar **1 Mouse** con **BILLETERA** (Ana tiene 50000 y el total es 59500).
   - Mensaje `Billetera: saldo insuficiente`, pero la compra queda **ENVIADO** y el stock baja.
4. Comprar con email **no registrado** y **EFECTIVO**.
   - Se aprueba y se marca **ENVIADO** sin cliente registrado.

## Dónde se rompe cada regla de negocio

- **Regla 1 — Stock:** `TiendaService.registrarCompra` ejecuta `producto.stock = producto.stock - solicitud.cantidad;` sin comparar contra el stock disponible. `Producto.stock` es `public`, así que nadie protege el estado.
- **Regla 2 — Cálculo por medio de pago:**
  - `TiendaService.registrarCompra` calcula el total a mano con `(1 - solicitud.descuento)` y sin tope del 20%.
  - `TiendaService.procesarPago` evalúa `instanceof Tarjeta` antes que `Transferencia`. Como `Transferencia extends Tarjeta`, la rama de transferencia (-5%) es **inalcanzable** y la transferencia entra por la rama de tarjeta (+3%).
  - El cálculo correcto existe en `Compra.calcularTotal()` (tope del 20%), pero **no se usa para cobrar**: por eso `totalCobrado` difiere de `totalCalculado`.
- **Regla 3 — Cliente y medio válidos:**
  - `buscarCliente` puede devolver `null` y nadie lo valida.
  - `construirMetodo` devuelve `null` para un medio desconocido; `procesarPago` responde "no soportado" pero la compra sigue.
  - `compra.estado = "ENVIADO"` se asigna **antes** de cobrar y sin revisar el resultado.
  - `Tarjeta.pagar` y `Billetera.realizarPago` sí validan saldo, pero el servicio ignora el resultado: igual descuenta stock y envía.

## Dónde se viola cada pilar de la POO

- **Abstracción:**
  - La misma operación tiene 4 nombres: `Tarjeta.pagar`, `Efectivo.hacerPago`, `Billetera.realizarPago` y `TiendaService.procesarPago`.
  - El total se calcula fuera de la compra; `Compra.calcularTotal()` queda sin usar.
  - El frontend duplica la fórmula en `App.totalDuplicado()`.
- **Encapsulamiento:**
  - Campos `public` en `Cliente`, `Producto`, `Compra`, `Tarjeta` y `Billetera`.
  - `TiendaService` muta directamente `producto.stock` y `compra.estado`, y copia saldos desde fuera (`tarjeta.saldo = cliente.saldo`).
- **Herencia:**
  - `Transferencia extends Tarjeta` ("una transferencia es una tarjeta"): se hereda solo para reutilizar `saldo` y `pagar`.
- **Polimorfismo:**
  - No existe una interfaz `MedioPago`. El servicio recibe `Object` y decide con una cadena de `instanceof`. Agregar un medio obliga a editar `procesarPago` y a cuidar el orden.

## Dónde se viola SOLID

- **SRP:** `TiendaService` registra clientes, lista catálogo, calcula total, controla stock, cobra y cambia estados. Demasiadas responsabilidades en una clase.
- **OCP:** `procesarPago` es una cadena `instanceof`; un medio nuevo exige modificarla (no está abierta a extensión).
- **LSP:** `Transferencia extends Tarjeta` cambia el contrato de `pagar` (no valida saldo) y el `instanceof` la trata como tarjeta, aplicando un recargo equivocado.
- **DIP:** controladores y servicio dependen de clases concretas (`new Tarjeta()`, `new Billetera()`, etc.) y de listas en memoria; no hay abstracciones ni inyección de una pasarela/repositorio.

## Limpieza del repositorio

- **Eliminados:** `src/` (`Main.java`, `tienda/*`, `pagos/*`, `.class`), `out/`, `.idea/` y `semana-minipoc-bad-practice.iml`.
- **Conservados intactos:** `README.md`, `Mini POC Semana 2.pdf` (raíz) y `semana-minipoc-bad-practice/Mini POC Semana 2.pdf`.

## Cómo se corregiría (para discusión, no implementado)

- Interfaz `MedioPago` con un método `procesar(total)` y polimorfismo real (OCP).
- Encapsular campos y validar en setters/constructores.
- Composición en lugar de `Transferencia extends Tarjeta`.
- Un resultado tipado (`Recibo`) en vez de decidir por texto.
- Validaciones explícitas de stock, cliente y medio antes de aprobar la compra.
- Un único cálculo de total dentro de la compra, reutilizado por el servicio.
