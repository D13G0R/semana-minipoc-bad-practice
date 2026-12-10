package com.sofka.poc.pagos;

public class Tarjeta {

    public double saldo;

    public Tarjeta() {
    }

    public String pagar(double totalAPagar) {
        if (saldo < totalAPagar) {
            return "saldo insuficiente";
        }
        saldo -= totalAPagar;
        return "Compra exitosa con tarjeta, su saldo actual es " + saldo;
    }
}
