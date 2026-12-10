import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({ providedIn: 'root' })
export class TiendaService {

  private http = inject(HttpClient);
  private base = '/api';

  registrarCliente(cliente: any): Observable<any> {
    return this.http.post(`${this.base}/clientes`, cliente);
  }

  listarClientes(): Observable<any[]> {
    return this.http.get<any[]>(`${this.base}/clientes`);
  }

  listarProductos(): Observable<any[]> {
    return this.http.get<any[]>(`${this.base}/productos`);
  }

  registrarCompra(compra: any): Observable<any> {
    return this.http.post(`${this.base}/compras`, compra);
  }

  listarCompras(): Observable<any[]> {
    return this.http.get<any[]>(`${this.base}/compras`);
  }
}
