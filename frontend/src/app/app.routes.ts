import { Routes } from '@angular/router';

export const routes: Routes = [
  { path: '', redirectTo: 'catalogo', pathMatch: 'full' },
  {
    path: 'catalogo',
    loadComponent: () => import('./components/catalogo/catalogo.component').then(m => m.CatalogoComponent)
  },
  {
    path: 'producto/nuevo',
    loadComponent: () => import('./components/producto-form/producto-form.component').then(m => m.ProductoFormComponent)
  },
  {
    path: 'producto/editar/:id',
    loadComponent: () => import('./components/producto-form/producto-form.component').then(m => m.ProductoFormComponent)
  },
  { path: '**', redirectTo: 'catalogo' }
];
