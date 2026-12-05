package tienda;

// VIOLACIÓN ENCAPSULAMIENTO: precio y stock son públicos y no se validan.
public class Producto {

    public String nombre;
    public double precio;
    public int stock;

    public Producto(String nombre, double precio, int stock) {
        this.nombre = nombre;
        this.precio = precio;
        this.stock = stock;
    }
}
