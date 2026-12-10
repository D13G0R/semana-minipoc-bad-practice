import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { TiendaService } from './tienda.service';

@Component({
  selector: 'app-root',
  imports: [FormsModule],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App implements OnInit {

  private tiendaService = inject(TiendaService);

  clientes = signal<any[]>([]);
  productos = signal<any[]>([]);
  compras = signal<any[]>([]);
  ultimaCompra = signal<any>(null);
  error = signal('');

  nuevoCliente: any = { nombre: '', email: '', telefono: '', saldo: 0 };
  compra: any = { clienteEmail: '', productoId: 1, cantidad: 1, descuento: 0, medioPago: 'TARJETA' };

  ngOnInit(): void {
    this.cargarTodo();
  }

  cargarTodo(): void {
    this.tiendaService.listarClientes().subscribe((datos) => this.clientes.set(datos));
    this.tiendaService.listarProductos().subscribe((datos) => this.productos.set(datos));
    this.tiendaService.listarCompras().subscribe((datos) => this.compras.set(datos));
  }

  registrarCliente(): void {
    this.tiendaService.registrarCliente(this.nuevoCliente).subscribe({
      next: (cliente) => {
        this.compra.clienteEmail = cliente.email;
        this.nuevoCliente = { nombre: '', email: '', telefono: '', saldo: 0 };
        this.error.set('');
        this.cargarTodo();
      },
      error: () => this.error.set('No se pudo registrar el cliente')
    });
  }

  registrarCompra(): void {
    this.tiendaService.registrarCompra(this.compra).subscribe({
      next: (compra) => {
        this.ultimaCompra.set(compra);
        this.error.set('');
        this.cargarTodo();
      },
      error: () => this.error.set('No se pudo registrar la compra')
    });
  }

  totalDuplicado(): number {
    const producto = this.productos().find((item) => item.id === this.compra.productoId);
    if (!producto) {
      return 0;
    }
    return producto.precio * this.compra.cantidad * 1.19 * (1 - this.compra.descuento);
  }
}
