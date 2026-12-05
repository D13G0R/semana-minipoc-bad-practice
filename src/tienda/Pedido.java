package tienda;

// VIOLACIÓN ENCAPSULAMIENTO: estado, cantidad y descuento son públicos;
// cualquiera puede saltarse el flujo CREADO -> PAGADO -> ENVIADO (R4).
public class Pedido {

    public static final double IVA = 0.19;
    public static final double DESCUENTO_MAXIMO = 0.20;

    public Cliente cliente;
    public Producto producto;
    public int cantidad;
    public double descuento; // porcentaje, ej. 0.10
    public String estado = "CREADO";

    public Pedido(Cliente cliente, Producto producto, int cantidad, double descuento) {
        this.cliente = cliente;
        this.producto = producto;
        this.cantidad = cantidad;
        this.descuento = descuento;
    }

    // R5: total = subtotal + IVA - descuento (máx 20%). La comisión de tarjeta
    // NO se puede calcular aquí porque Pedido no sabe con qué se paga
    // (no existe el concepto MetodoPago -> abstracción rota).
    public double calcularTotal() {
        double desc = Math.min(descuento, DESCUENTO_MAXIMO);
        double subtotal = producto.precio * cantidad;
        return subtotal * (1 + IVA) * (1 - desc);
    }
}
