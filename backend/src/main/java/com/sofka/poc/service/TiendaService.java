package com.sofka.poc.service;

import com.sofka.poc.model.Cliente;
import com.sofka.poc.model.Compra;
import com.sofka.poc.model.CompraRequest;
import com.sofka.poc.model.Producto;
import com.sofka.poc.pagos.Billetera;
import com.sofka.poc.pagos.Efectivo;
import com.sofka.poc.pagos.Tarjeta;
import com.sofka.poc.pagos.Transferencia;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class TiendaService {

    private final List<Cliente> clientes = new ArrayList<>();
    private final List<Producto> productos = new ArrayList<>();
    private final List<Compra> compras = new ArrayList<>();
    private int siguienteCompraId = 1;

    public TiendaService() {
        productos.add(new Producto(1, "Audifonos", 100000, 1));
        productos.add(new Producto(2, "Teclado", 150000, 5));
        productos.add(new Producto(3, "Mouse", 50000, 3));
    }

    public Cliente registrarCliente(Cliente cliente) {
        clientes.add(cliente);
        return cliente;
    }

    public List<Cliente> listarClientes() {
        return clientes;
    }

    public List<Producto> listarProductos() {
        return productos;
    }

    public List<Compra> listarCompras() {
        return compras;
    }

    public Compra registrarCompra(CompraRequest solicitud) {
        Producto producto = buscarProducto(solicitud.productoId);
        Cliente cliente = buscarCliente(solicitud.clienteEmail);

        producto.stock = producto.stock - solicitud.cantidad;

        double total = producto.precio * solicitud.cantidad * (1 + 0.19) * (1 - solicitud.descuento);

        Compra compra = new Compra();
        compra.id = siguienteCompraId++;
        compra.clienteEmail = solicitud.clienteEmail;
        compra.productoId = producto.id;
        compra.productoNombre = producto.nombre;
        compra.precioUnitario = producto.precio;
        compra.cantidad = solicitud.cantidad;
        compra.descuento = solicitud.descuento;
        compra.medioPago = solicitud.medioPago;
        compra.estado = "ENVIADO";

        Object metodo = construirMetodo(solicitud.medioPago, cliente);
        String resultado = procesarPago(metodo, total);
        compra.mensaje = resultado;
        compra.totalCobrado = total;
        compras.add(compra);
        return compra;
    }

    private Producto buscarProducto(int productoId) {
        for (Producto producto : productos) {
            if (producto.id == productoId) {
                return producto;
            }
        }
        return null;
    }

    private Cliente buscarCliente(String email) {
        for (Cliente cliente : clientes) {
            if (cliente.email != null && cliente.email.equals(email)) {
                return cliente;
            }
        }
        return null;
    }

    private Object construirMetodo(String medioPago, Cliente cliente) {
        if ("TARJETA".equals(medioPago)) {
            Tarjeta tarjeta = new Tarjeta();
            tarjeta.saldo = cliente != null ? cliente.saldo : 0;
            return tarjeta;
        }
        if ("TRANSFERENCIA".equals(medioPago)) {
            Transferencia transferencia = new Transferencia();
            transferencia.cuenta = cliente != null ? cliente.email : null;
            return transferencia;
        }
        if ("EFECTIVO".equals(medioPago)) {
            return new Efectivo();
        }
        if ("BILLETERA".equals(medioPago)) {
            Billetera billetera = new Billetera();
            billetera.saldo = cliente != null ? cliente.saldo : 0;
            return billetera;
        }
        return null;
    }

    static String procesarPago(Object metodo, double total) {
        if (metodo instanceof Tarjeta tarjeta) {
            return "Tarjeta: " + tarjeta.pagar(total * 1.03);
        }
        if (metodo instanceof Transferencia transferencia) {
            return "Transferencia: " + transferencia.pagar(total * 0.95);
        }
        if (metodo instanceof Efectivo efectivo) {
            return "Efectivo: " + efectivo.hacerPago(total);
        }
        if (metodo instanceof Billetera billetera) {
            return "Billetera: " + billetera.realizarPago(total);
        }
        return "Medio de pago no soportado: " + metodo;
    }
}
