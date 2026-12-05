import pagos.Deuna;
import pagos.Nequi;
import pagos.Tarjeta;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        String cliente = "Ana";  String producto = "Audífonos";  double precio = 120000;

        Nequi nequi = new Nequi();  Tarjeta tarjeta = new Tarjeta();  Deuna deuna = new Deuna();

        nequi.saldo = 10000000;  tarjeta.saldo = 200000;  deuna.saldo = -30000;


        System.out.println(procesarPago(tarjeta, precio));


        List<Object> metodos = List.of(nequi, tarjeta, deuna);
        for (Object m : metodos) {
            // m.pagar(precio);
            System.out.println(procesarPago(m, precio));
        }

        System.out.println(nequi.hacerPago(precio));  // saldo insuficiente
        nequi.saldo -= precio;                    // se cobra igual
        System.out.println("Saldo Nequi: " + nequi.saldo); // -70000

        System.out.println("Saldo Deuna: " + deuna.saldo);
    }

    // Cadena instanceof: cada método nuevo obliga a editar aquí
    static String procesarPago(Object metodo, double total) {
        if (metodo instanceof Nequi n)   return "Nequi: "   + n.hacerPago(total);
        if (metodo instanceof Tarjeta t) return "Tarjeta: " + t.pagar(total);
        if (metodo instanceof Deuna d)   return "Deuna: "   + d.procesarPago(total);
        return "Método de pago no soportado: " + metodo;
    }
}