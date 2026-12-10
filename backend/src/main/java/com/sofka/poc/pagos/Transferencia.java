package com.sofka.poc.pagos;

public class Transferencia extends Tarjeta {

    public String cuenta;

    public Transferencia() {
    }

    @Override
    public String pagar(double totalAPagar) {
        saldo -= totalAPagar;
        return "Compra exitosa por transferencia, su saldo actual es " + saldo;
    }
}
