import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { ProductoService } from '../../services/producto.service';
import { Producto } from '../../models/producto.model';

@Component({
  selector: 'app-catalogo',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './catalogo.component.html'
})
export class CatalogoComponent implements OnInit {

  productos: Producto[] = [];
  categorias: string[] = [];
  cargando = false;
  error = '';
  buscar = '';
  categoriaActiva = '';

  readonly FALLBACK = 'https://placehold.co/400x220/1a1a2e/c9a84c?text=Sin+imagen';

  constructor(private svc: ProductoService, private router: Router) {}

  ngOnInit() {
    this.cargar();
    this.svc.categorias().subscribe({ next: c => this.categorias = c, error: () => {} });
  }

  cargar() {
    this.cargando = true;
    this.error = '';
    this.svc.listar(this.buscar || undefined, this.categoriaActiva || undefined)
      .subscribe({
        next: data => { this.productos = data; this.cargando = false; },
        error: () => {
          this.error = 'No se pudo conectar con el servidor. Verifica que el backend esté activo en el puerto 8080.';
          this.cargando = false;
        }
      });
  }

  filtrarCategoria(cat: string) {
    this.categoriaActiva = this.categoriaActiva === cat ? '' : cat;
    this.buscar = '';
    this.cargar();
  }

  limpiar() {
    this.buscar = '';
    this.categoriaActiva = '';
    this.cargar();
  }

  editar(id: number) {
    this.router.navigate(['/producto/editar', id]);
  }

  nuevo() {
    this.router.navigate(['/producto/nuevo']);
  }

  eliminar(id: number, nombre: string) {
    if (!confirm(`¿Eliminar "${nombre}"?`)) return;
    this.svc.eliminar(id).subscribe({
      next: () => this.productos = this.productos.filter(p => p.id !== id),
      error: () => alert('Error al eliminar el producto.')
    });
  }

  stockClase(estado?: string): string {
    if (estado === 'Sin stock')  return 'badge-danger';
    if (estado === 'Poco stock') return 'badge-warn';
    return 'badge-ok';
  }

  imgError(e: Event) {
    (e.target as HTMLImageElement).src = this.FALLBACK;
  }

  trackById(_: number, p: Producto) { return p.id; }
}
