import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Router, ActivatedRoute, RouterLink } from '@angular/router';
import { ProductoService } from '../../services/producto.service';

@Component({
  selector: 'app-producto-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './producto-form.component.html'
})
export class ProductoFormComponent implements OnInit {

  form!: FormGroup;
  esEdicion = false;
  productoId?: number;
  cargando = false;
  guardando = false;
  error = '';
  exito = '';

  constructor(
    private fb: FormBuilder,
    private svc: ProductoService,
    private router: Router,
    private route: ActivatedRoute
  ) {}

  ngOnInit() {
    this.form = this.fb.group({
      nombre:      ['', [Validators.required, Validators.maxLength(100)]],
      descripcion: ['', Validators.maxLength(500)],
      precio:      [null, [Validators.required, Validators.min(0.01)]],
      stock:       [null, [Validators.required, Validators.min(0)]],
      categoria:   ['', Validators.maxLength(100)],
      imagenUrl:   ['', Validators.maxLength(300)]
    });

    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.esEdicion = true;
      this.productoId = +id;
      this.cargando = true;
      this.svc.obtenerPorId(this.productoId).subscribe({
        next: p => { this.form.patchValue(p); this.cargando = false; },
        error: () => { this.error = 'No se pudo cargar el producto.'; this.cargando = false; }
      });
    }
  }

  onSubmit() {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }

    this.guardando = true;
    this.error = '';

    const op = this.esEdicion
      ? this.svc.actualizar(this.productoId!, this.form.value)
      : this.svc.crear(this.form.value);

    op.subscribe({
      next: () => {
        this.exito = this.esEdicion ? 'Producto actualizado.' : 'Producto creado.';
        this.guardando = false;
        setTimeout(() => this.router.navigate(['/catalogo']), 1200);
      },
      error: err => {
        this.error = err?.error?.mensaje || 'Error al guardar.';
        this.guardando = false;
      }
    });
  }

  invalido(campo: string) {
    const c = this.form.get(campo);
    return c?.invalid && c?.touched;
  }

  errorMsg(campo: string): string {
    const e = this.form.get(campo)?.errors;
    if (!e) return '';
    if (e['required'])   return 'Campo obligatorio';
    if (e['min'])        return `Mínimo ${e['min'].min}`;
    if (e['maxlength'])  return `Máximo ${e['maxlength'].requiredLength} caracteres`;
    return 'Valor inválido';
  }
}
