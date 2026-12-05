package tienda;

import pagos.Nequi;

// VIOLACIÓN HERENCIA: "un Cliente ES UN Nequi" es falso.
// Se hereda solo para reutilizar saldo y hacerPago(); el cliente queda
// atado a una sola billetera y expone su saldo como si fuera suyo.
public class Cliente extends Nequi {

    public String nombre;

    public Cliente(String nombre) {
        this.nombre = nombre;
    }
}
