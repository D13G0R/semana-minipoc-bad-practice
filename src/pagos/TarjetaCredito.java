package pagos;

// VIOLACIÓN HERENCIA: se hereda de Tarjeta solo para reutilizar código,
// pero el hijo NO respeta el contrato del padre (Liskov):
// Tarjeta valida el saldo; TarjetaCredito lo ignora "porque tiene cupo".
public class TarjetaCredito extends Tarjeta {

    @Override
    public String pagar(Double totalAPagar) {
        saldo -= totalAPagar; // sin validar: el saldo puede quedar negativo (rompe R1 y R2)
        return "Compra exitosa (crédito), su saldo actual es " + saldo;
    }
}
