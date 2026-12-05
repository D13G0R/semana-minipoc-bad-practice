# Mini POC Semana 2 – Romper los pilares de la POO a propósito

## Dominio: Tienda en línea con pagos digitales
Un **cliente** compra un **producto**. Se crea un **pedido**, que el cliente paga con uno de varios **métodos de pago**.

| Entidad | Variantes / atributos | Estado que cambia | Cálculo |
|---|---|---|---|
| Método de pago (sin tipo común, a propósito) | `Nequi`, `Tarjeta`, `Deuna`, `TarjetaCredito` | `saldo` | Tarjeta: comisión del 3% |
| `Producto` | `nombre`, `precio`, `stock` | `stock` | — |
| `Cliente` | `nombre` | — | — |
| `Pedido` | `cantidad`, `descuento` | `estado`: CREADO → PAGADO → ENVIADO | total con IVA y descuento |

## Reglas de negocio
- **R1.** No se puede pagar si el saldo es menor que el total.
- **R2.** El saldo nunca puede ser negativo.
- **R3.** No se vende sin stock y el stock nunca es negativo.
- **R4.** Un pedido solo pasa a PAGADO si el pago fue exitoso, y solo se ENVÍA si está PAGADO.
- **R5.** Total = subtotal × 1.19 (IVA) × (1 − descuento), con un descuento máximo del 20%. Con tarjeta se suma una comisión del 3%.

## Violaciones y fallos observados
| Pilar | Cómo se viola | Regla rota | Salida observada |
|---|---|---|---|
| Polimorfismo | No hay interfaz `MetodoPago`. `Main.procesarPago(Object, double)` usa una cadena de `instanceof`, y `m.pagar()` sobre `Object` no compila | Extensibilidad | `Método de pago no soportado: Efectivo` |
| Abstracción | La misma operación tiene 3 nombres (`hacerPago`, `pagar`, `procesarPago`). `Main` conoce la comisión, decide el éxito del pago leyendo texto y calcula el total a mano | R5 | Total según R5 = `110313.0` frente a total en Main = `50000.0` |
| Herencia | `TarjetaCredito extends Tarjeta` y sobrescribe `pagar` sin validar (viola Liskov). `Cliente extends Nequi` ("un cliente es una billetera") | R1, R2 | Saldo del crédito = `-100313.0`. `¿Ana es un Nequi? true` |
| Encapsulamiento | `saldo`, `stock`, `precio` y `estado` son `public`, y `Main` los modifica sin pasar por ningún método | R2, R3, R4 | Saldo Nequi = `-57100.0`, stock = `-3`, pedido `ENVIADO sin pago`, total del teclado = `0.0` |

## Ejecución
```bash
javac -d out $(find src -name "*.java")
java -cp out Main
```
