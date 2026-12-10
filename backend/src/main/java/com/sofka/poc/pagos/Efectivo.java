package com.sofka.poc.pagos;

public class Efectivo {

    public double entregado;

    public Efectivo() {
    }

    public String hacerPago(double totalAPagar) {
        entregado += totalAPagar;
        return "Compra exitosa en efectivo, dinero entregado " + entregado;
    }
}
