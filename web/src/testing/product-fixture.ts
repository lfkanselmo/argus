import { Product } from '../app/core/models/product.model';

export function aProduct(overrides: Partial<Product> = {}): Product {
  return {
    id: 1,
    url: 'https://articulo.mercadolibre.com.co/MCO-1',
    name: 'Guantes moto Suomy',
    targetPrice: 180000,
    siteKey: 'mercadolibre',
    active: true,
    createdAt: '2026-09-01T00:00:00Z',
    lastPrice: 172500,
    lastCheckedAt: '2026-09-05T00:00:00Z',
    ...overrides,
  };
}
