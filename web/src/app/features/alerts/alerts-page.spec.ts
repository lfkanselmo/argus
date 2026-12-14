import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { API_BASE_URL } from '../../core/config/api.config';
import { PriceAlert } from '../../core/models/price-alert.model';
import { Product } from '../../core/models/product.model';
import { aProduct } from '../../../testing/product-fixture';
import { AlertsPage } from './alerts-page';

function anAlert(overrides: Partial<PriceAlert> = {}): PriceAlert {
  return {
    id: 1,
    productId: 1,
    reason: 'PRICE_DROP',
    previousPrice: 198000,
    newPrice: 172500,
    triggeredAt: '2026-09-05T00:00:00Z',
    ...overrides,
  };
}

describe('AlertsPage', () => {
  let httpMock: HttpTestingController;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AlertsPage],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    }).compileComponents();
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  async function render(alerts: PriceAlert[], products: Product[]): Promise<HTMLElement> {
    const fixture = TestBed.createComponent(AlertsPage);
    fixture.detectChanges();
    httpMock.expectOne(`${API_BASE_URL}/alerts`).flush(alerts);
    httpMock.expectOne(`${API_BASE_URL}/products`).flush(products);
    await fixture.whenStable();
    return fixture.nativeElement as HTMLElement;
  }

  it('muestra el estado vacío cuando no hay alertas', async () => {
    const element = await render([], []);

    expect(element.textContent).toContain('Todavía no se disparó ninguna alerta');
  });

  it('muestra una bajada de precio con el nombre del producto y los dos precios', async () => {
    const element = await render([anAlert()], [aProduct()]);

    expect(element.querySelector('.alert-reason')?.textContent).toBe('Bajó de precio');
    expect(element.querySelector('.alert-product')?.textContent).toBe('Guantes moto Suomy');
    expect(element.querySelector('.alert-detail')?.textContent?.trim()).toBe('$198.000 → $172.500');
  });

  it('muestra un guion cuando falta uno de los precios', async () => {
    const element = await render([anAlert({ previousPrice: null })], [aProduct()]);

    expect(element.querySelector('.alert-detail')?.textContent?.trim()).toBe('— → $172.500');
  });

  it('muestra un fallo de lectura sin detalle de precios', async () => {
    const element = await render(
      [anAlert({ reason: 'PARSE_FAILURE', previousPrice: null, newPrice: null })],
      [aProduct()],
    );

    expect(element.querySelector('.alert-reason')?.textContent).toBe('Fallo de lectura sostenido');
    expect(element.querySelector('.parse-failure')).not.toBeNull();
    expect(element.querySelector('.alert-detail')).toBeNull();
  });

  it('usa la URL del producto cuando no tiene nombre', async () => {
    const element = await render([anAlert()], [aProduct({ name: null })]);

    expect(element.querySelector('.alert-product')?.textContent).toBe(
      'https://articulo.mercadolibre.com.co/MCO-1',
    );
  });

  it('identifica por su id un producto que ya no existe', async () => {
    const element = await render([anAlert({ productId: 9 })], []);

    expect(element.querySelector('.alert-product')?.textContent).toBe('Producto #9');
  });

  it('muestra un error si la API falla', async () => {
    const fixture = TestBed.createComponent(AlertsPage);
    fixture.detectChanges();
    httpMock
      .expectOne(`${API_BASE_URL}/alerts`)
      .flush(null, { status: 500, statusText: 'Server Error' });
    httpMock.match(`${API_BASE_URL}/products`);
    await fixture.whenStable();

    expect((fixture.nativeElement as HTMLElement).textContent).toContain(
      'No se pudo cargar el historial de alertas.',
    );
  });
});
