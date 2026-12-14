import { Routes } from '@angular/router';
import { ProductsPage } from './features/products/products-page';

export const routes: Routes = [
  { path: '', component: ProductsPage },
  {
    path: 'products/:id',
    loadComponent: () =>
      import('./features/trend/product-trend-page').then((m) => m.ProductTrendPage),
  },
  {
    path: 'alerts',
    loadComponent: () => import('./features/alerts/alerts-page').then((m) => m.AlertsPage),
  },
  { path: '**', redirectTo: '' },
];
