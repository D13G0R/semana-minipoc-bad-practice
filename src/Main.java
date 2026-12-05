import pagos.Deuna;
import pagos.Nequi;
import pagos.Tarjeta;
import pagos.TarjetaCredito;
import tienda.Cliente;
import tienda.Pedido;
import tienda.Producto;

import java.util.List;

public class Main {

    public static void main(String[] args) {

        // 1. Datos de la compra
        Cliente ana = new Cliente("Ana");
        Producto audifonos = new Producto("Audífonos", 100000, 1);
        Pedido pedido = new Pedido(ana, audifonos, 2, 0.50);

        // 2. Métodos de pago de Ana
        Nequi nequi = new Nequi();
        TarjetaCredito credito = new TarjetaCredito();
        nequi.saldo = 50000;     // VIOLACIÓN ENCAPSULAMIENTO: estado asignado desde fuera
        credito.saldo = 10000;
        double saldoInicialCredito = credito.saldo;
        List<Object> metodos = List.of("Efectivo", nequi, credito); // VIOLACIÓN POLIMORFISMO: no hay tipo común

        // 3. Total calculado a mano, ignorando pedido.calcularTotal()
        double total = audifonos.precio * pedido.cantidad * 1.19 * (1 - pedido.descuento); // VIOLACIÓN ABSTRACCIÓN
        System.out.println(ana.nombre + " compra " + pedido.cantidad + " " + audifonos.nombre + " | total: " + total);

        // 4. Despacho anticipado
        pedido.estado = "ENVIADO"; // VIOLACIÓN ENCAPSULAMIENTO: se salta CREADO -> PAGADO -> ENVIADO
        boolean pagadoAntesDeEnviar = false;

        // 5. Cobro: se prueba cada método hasta que uno funcione
        for (Object metodo : metodos) {
            String resultado = procesarPago(metodo, total);
            System.out.println("  " + resultado);
            if (resultado.contains("Compra exitosa")) { // VIOLACIÓN ABSTRACCIÓN: el éxito se lee del texto
                break;
            }
        }

        // 6. Descuento de stock sin validar
        audifonos.stock -= pedido.cantidad; // VIOLACIÓN ENCAPSULAMIENTO

        // 7. Verificación de reglas
        System.out.println("\nReglas de negocio:");
        regla("R1 saldo suficiente para pagar", saldoInicialCredito >= total);
        regla("R2 saldo nunca negativo (crédito: " + credito.saldo + ")", credito.saldo >= 0);
        regla("R3 stock nunca negativo (stock: " + audifonos.stock + ")", audifonos.stock >= 0);
        regla("R4 enviado solo si estaba pagado (estado: " + pedido.estado + ")", pagadoAntesDeEnviar);
        regla("R5 total correcto (Main: " + total + " / R5: " + pedido.calcularTotal() + ")",
                total == pedido.calcularTotal());
    }

    // VIOLACIÓN POLIMORFISMO + ABSTRACCIÓN: pregunta el tipo, conoce el nombre de cada
    // método y la comisión de la tarjeta. Un método de pago nuevo obliga a editar aquí.
    // TarjetaCredito entra por la rama Tarjeta (VIOLACIÓN HERENCIA: paga sin validar saldo).
    static String procesarPago(Object metodo, double total) {
        if (metodo instanceof Nequi n)   return "Nequi: "   + n.hacerPago(total);
        if (metodo instanceof Tarjeta t) return "Tarjeta: " + t.pagar(total * 1.03);
        if (metodo instanceof Deuna d)   return "Deuna: "   + d.procesarPago(total);
        return "Método de pago no soportado: " + metodo;
    }

    static void regla(String descripcion, boolean cumple) {
        System.out.println("  " + (cumple ? "✔ " : "✘ ") + descripcion);
    }
}
