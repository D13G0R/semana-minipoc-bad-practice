package com.sofka.poc.model;

public class Compra {

    public static final double IVA = 0.19;
    public static final double DESCUENTO_MAXIMO = 0.20;

    public int id;
    public String clienteEmail;
    public int productoId;
    public String productoNombre;
    public double precioUnitario;
    public int cantidad;
    public double descuento;
    public String medioPago;
    public String estado;
    public double totalCobrado;
    public String mensaje;

    public Compra() {
    }

    public double calcularTotal() {
        double descuentoAplicado = Math.min(descuento, DESCUENTO_MAXIMO);
        double subtotal = precioUnitario * cantidad;
        return subtotal * (1 + IVA) * (1 - descuentoAplicado);
    }

    public double getTotalCalculado() {
        return calcularTotal();
    }
}
