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

        // ===== 0. PREPARACIÓN =====
        Cliente ana = new Cliente("Ana");
        Producto audifonos = new Producto("Audífonos", 100000, 2);
        Pedido pedido = new Pedido(ana, audifonos, 1, 0.10);
        double total = pedido.calcularTotal(); // 100000 * 1.19 * 0.90 = 107100

        Nequi nequi = new Nequi();
        Tarjeta tarjeta = new Tarjeta();
        Deuna deuna = new Deuna();
        TarjetaCredito credito = new TarjetaCredito();

        // VIOLACIÓN ENCAPSULAMIENTO: el estado se asigna desde fuera, sin validar
        nequi.saldo = 50000;
        tarjeta.saldo = 200000;
        deuna.saldo = 300000;
        credito.saldo = 10000;

        titulo("0. Compra: " + ana.nombre + " compra " + pedido.cantidad + " " + audifonos.nombre
                + " | total con IVA y 10% desc = " + total);

        // ===== 1. COMPRA CORRECTA =====
        titulo("1. Compra correcta con Tarjeta");
        String resultado = procesarPago(tarjeta, total);
        System.out.println(resultado);
        // VIOLACIÓN ABSTRACCIÓN: Main decide si el pago fue exitoso leyendo el texto
        if (resultado.contains("Compra exitosa")) {
            pedido.estado = "PAGADO";
            audifonos.stock -= pedido.cantidad;
        }
        System.out.println("Estado pedido: " + pedido.estado + " | stock: " + audifonos.stock);

        // ===== 2. POLIMORFISMO =====
        titulo("2. VIOLACIÓN POLIMORFISMO -> rompe la regla de extensibilidad");
        List<Object> metodos = List.of(nequi, deuna, "Efectivo");
        for (Object m : metodos) {
            // m.pagar(total);  // NO COMPILA: no existe un tipo común MetodoPago
            System.out.println(procesarPago(m, total));
        }
        System.out.println("-> 'Efectivo' no existe para el sistema hasta que se edite procesarPago().");

        // ===== 3. HERENCIA =====
        titulo("3. VIOLACIÓN HERENCIA -> rompe R1 y R2");
        System.out.println("TarjetaCredito con saldo " + credito.saldo + " paga " + total);
        System.out.println(procesarPago(credito, total)); // entra por la rama 'instanceof Tarjeta'
        System.out.println("-> El hijo no respeta al padre: saldo final = " + credito.saldo + " (negativo)");

        ana.saldo = 20000;
        System.out.println("¿Ana es un Nequi? " + (ana instanceof Nequi));
        System.out.println(procesarPago(ana, total)); // el cliente se trata como método de pago
        System.out.println("-> Un Cliente se cuela como billetera Nequi en el flujo de pagos.");

        // ===== 4. ENCAPSULAMIENTO =====
        titulo("4. VIOLACIÓN ENCAPSULAMIENTO -> rompe R2, R3 y R4");
        System.out.println(nequi.hacerPago(total));         // saldo insuficiente
        nequi.saldo -= total;                                // se cobra igual
        System.out.println("R2 rota: saldo Nequi = " + nequi.saldo);

        audifonos.stock = -3;
        System.out.println("R3 rota: stock Audífonos = " + audifonos.stock);

        Pedido pedido2 = new Pedido(ana, audifonos, 1, 0.0);
        pedido2.estado = "ENVIADO";                          // sin haber pagado
        System.out.println("R4 rota: pedido2 estado = " + pedido2.estado + " sin pago");

        Producto teclado = new Producto("Teclado", 80000, 5);
        teclado.precio = 0;
        Pedido pedido3 = new Pedido(ana, teclado, 1, 0.0);
        System.out.println("Precio manipulado: total Teclado = " + pedido3.calcularTotal());

        // ===== 5. ABSTRACCIÓN =====
        titulo("5. VIOLACIÓN ABSTRACCIÓN -> rompe R5");
        double totalCorrecto = pedido.calcularTotal() * 1.03;  // con comisión de tarjeta
        double totalManual = audifonos.precio * pedido.cantidad * 0.5; // Main calcula a mano: 50% desc, sin IVA ni comisión
        System.out.println("Total según R5 (tarjeta): " + totalCorrecto);
        System.out.println("Total calculado a mano en Main: " + totalManual);
        System.out.println("-> Cada cliente del código recalcula el total con su propia fórmula.");

        // ===== 6. RESUMEN =====
        titulo("6. Resumen final");
        System.out.println("Nequi: " + nequi.saldo + " | Tarjeta: " + tarjeta.saldo
                + " | Deuna: " + deuna.saldo + " | Crédito: " + credito.saldo + " | Ana(Nequi): " + ana.saldo);
        System.out.println("Stock Audífonos: " + audifonos.stock
                + " | Pedido1: " + pedido.estado + " | Pedido2: " + pedido2.estado);
    }

    // VIOLACIÓN POLIMORFISMO + ABSTRACCIÓN:
    // - recibe Object y pregunta el tipo con instanceof
    // - conoce el nombre distinto del método de cada clase (hacerPago / pagar / procesarPago)
    // - conoce detalles internos (la comisión de la tarjeta)
    // Cada método de pago nuevo obliga a modificar este método.
    static String procesarPago(Object metodo, double total) {
        if (metodo instanceof Nequi n)   return "Nequi: "   + n.hacerPago(total);
        if (metodo instanceof Tarjeta t) return "Tarjeta: " + t.pagar(total * 1.03); // comisión 3%
        if (metodo instanceof Deuna d)   return "Deuna: "   + d.procesarPago(total);
        return "Método de pago no soportado: " + metodo;
    }

    static void titulo(String texto) {
        System.out.println("\n=== " + texto + " ===");
    }
}
