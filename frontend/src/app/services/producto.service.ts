import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import { ApiResponse, Producto } from '../models/producto.model';

@Injectable({ providedIn: 'root' })
export class ProductoService {

  private readonly api = 'http://localhost:8080/api/productos';

  constructor(private http: HttpClient) {}

  listar(buscar?: string, categoria?: string): Observable<Producto[]> {
    let params = new HttpParams();
    if (buscar)    params = params.set('buscar', buscar);
    if (categoria) params = params.set('categoria', categoria);
    return this.http.get<ApiResponse<Producto[]>>(this.api, { params })
      .pipe(map(r => r.data));
  }

  obtenerPorId(id: number): Observable<Producto> {
    return this.http.get<ApiResponse<Producto>>(`${this.api}/${id}`)
      .pipe(map(r => r.data));
  }

  categorias(): Observable<string[]> {
    return this.http.get<ApiResponse<string[]>>(`${this.api}/categorias`)
      .pipe(map(r => r.data));
  }

  crear(p: Producto): Observable<Producto> {
    return this.http.post<ApiResponse<Producto>>(this.api, p)
      .pipe(map(r => r.data));
  }

  actualizar(id: number, p: Producto): Observable<Producto> {
    return this.http.put<ApiResponse<Producto>>(`${this.api}/${id}`, p)
      .pipe(map(r => r.data));
  }

  eliminar(id: number): Observable<void> {
    return this.http.delete<any>(`${this.api}/${id}`)
      .pipe(map(() => void 0));
  }
}
