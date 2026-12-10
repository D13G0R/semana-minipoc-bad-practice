# Mini POC Semana 2 – Romper los pilares de la POO a propósito

## Dominio: Tienda en línea con pagos digitales
Un **cliente** compra un **producto**. Se crea un **pedido**, que el cliente paga con uno de varios **métodos de pago**.

| Entidad                                      | Variantes / atributos                         | Estado que cambia                   | Cálculo                   |
| -------------------------------------------- | --------------------------------------------- | ----------------------------------- | ------------------------- |
| Método de pago (sin tipo común, a propósito) | `Nequi`, `Tarjeta`, `Deuna`, `TarjetaCredito` | `saldo`                             | Tarjeta: comisión del 3%  |
| `Producto`                                   | `nombre`, `precio`, `stock`                   | `stock`                             | —                         |
| `Cliente`                                    | `nombre`                                      | —                                   | —                         |
| `Pedido`                                     | `cantidad`, `descuento`                       | `estado`: CREADO → PAGADO → ENVIADO | total con IVA y descuento |

## Reglas de negocio
- **R1.** No se puede pagar si el saldo es menor que el total.
- **R2.** El saldo nunca puede ser negativo.
- **R3.** No se vende sin stock y el stock nunca es negativo.
- **R4.** Un pedido solo pasa a PAGADO si el pago fue exitoso, y solo se ENVÍA si está PAGADO.
- **R5.** Total = subtotal × 1.19 (IVA) × (1 − descuento), con un descuento máximo del 20%. Con tarjeta se suma una comisión del 3%.

## Violaciones y fallos observados
`Main` ejecuta **un solo flujo**: Ana compra 2 Audífonos (hay 1 en stock) con un descuento del 50%. Paga con su billetera: Efectivo, luego Nequi, luego Tarjeta de crédito.

| Pilar           | Cómo se viola                                                                                                                                                                                                 | Regla rota     | Salida observada                                         |
| --------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | -------------- | -------------------------------------------------------- |
| Polimorfismo    | No hay interfaz `MetodoPago`. Los métodos van en un `List<Object>` y `procesarPago` usa una cadena de `instanceof`                                                                                            | Extensibilidad | `Método de pago no soportado: Efectivo`                  |
| Abstracción     | La misma operación tiene 3 nombres (`hacerPago`, `pagar`, `procesarPago`). `Main` calcula el total a mano, conoce la comisión de la tarjeta y decide si el pago salió bien leyendo el texto                   | R5             | `R5 total correcto (Main: 119000.0 / R5: 190400.0)` ✘    |
| Herencia        | `TarjetaCredito extends Tarjeta` sobrescribe `pagar` sin validar el saldo (viola Liskov) y entra por la rama `Tarjeta` sin que nadie lo note. Además, `Cliente extends Nequi` ("un cliente es una billetera") | R1, R2         | `Compra exitosa (crédito), su saldo actual es -112570.0` |
| Encapsulamiento | `saldo`, `stock`, `estado` y `precio` son `public`. `Main` asigna los saldos, marca el pedido `ENVIADO` antes de cobrar y descuenta el stock sin validar                                                      | R2, R3, R4     | `stock: -1`, `estado: ENVIADO` sin pago                  |

Al final, `Main` revisa cada regla (R1–R5) contra el estado real y las cinco salen ✘.

## Ejecución
```bash
javac -d out $(find src -name "*.java")
java -cp out Main
```
