import { Type } from '@angular/core';
import { AlertsPage } from './features/alerts/alerts-page';
import { ProductTrendPage } from './features/trend/product-trend-page';
import { routes } from './app.routes';

describe('routes', () => {
  it.each<[string, Type<unknown>]>([
    ['products/:id', ProductTrendPage],
    ['alerts', AlertsPage],
  ])('carga bajo demanda la página de %s', async (path, page) => {
    const route = routes.find((candidate) => candidate.path === path);

    const component = await route?.loadComponent?.();

    expect(component).toBe(page);
  });
});
