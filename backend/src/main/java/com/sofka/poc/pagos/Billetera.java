package com.sofka.poc.pagos;

public class Billetera {

    public double saldo;

    public Billetera() {
    }

    public String realizarPago(double totalAPagar) {
        if (saldo < totalAPagar) {
            return "saldo insuficiente";
        }
        saldo -= totalAPagar;
        return "Compra exitosa con billetera, su saldo actual es " + saldo;
    }
}
