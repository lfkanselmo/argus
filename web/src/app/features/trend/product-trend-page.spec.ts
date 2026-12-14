import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { ActivatedRoute, convertToParamMap, provideRouter } from '@angular/router';
import { API_BASE_URL } from '../../core/config/api.config';
import { PriceHistoryPoint } from '../../core/models/price-history-point.model';
import { Product } from '../../core/models/product.model';
import { aProduct } from '../../../testing/product-fixture';
import { ProductTrendPage } from './product-trend-page';

vi.mock('echarts/core', () => ({
  use: vi.fn(),
  init: vi.fn(() => ({ setOption: vi.fn(), resize: vi.fn(), dispose: vi.fn() })),
}));

const HISTORY: PriceHistoryPoint[] = [
  { price: 198000, status: 'OK', scrapedAt: '2026-09-01T00:00:00Z' },
  { price: 172500, status: 'OK', scrapedAt: '2026-09-05T00:00:00Z' },
];

describe('ProductTrendPage', () => {
  let httpMock: HttpTestingController;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ProductTrendPage],
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        provideRouter([]),
        {
          provide: ActivatedRoute,
          useValue: { snapshot: { paramMap: convertToParamMap({ id: '1' }) } },
        },
      ],
    }).compileComponents();
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  async function render(product: Product, history: PriceHistoryPoint[]): Promise<HTMLElement> {
    const fixture = TestBed.createComponent(ProductTrendPage);
    fixture.detectChanges();
    httpMock.expectOne(`${API_BASE_URL}/products/1`).flush(product);
    httpMock.expectOne(`${API_BASE_URL}/products/1/history`).flush(history);
    await fixture.whenStable();
    return fixture.nativeElement as HTMLElement;
  }

  it('muestra el producto, su precio actual, el objetivo y el gráfico', async () => {
    const element = await render(aProduct(), HISTORY);

    expect(element.querySelector('h1')?.textContent).toBe('Guantes moto Suomy');
    expect(element.textContent).toContain('$172.500');
    expect(element.textContent).toContain('$180.000');
    expect(element.querySelector('app-price-chart')).not.toBeNull();
  });

  it('usa la URL como título y un guion sin precio objetivo', async () => {
    const element = await render(aProduct({ name: null, targetPrice: null }), HISTORY);

    expect(element.querySelector('h1')?.textContent).toBe(
      'https://articulo.mercadolibre.com.co/MCO-1',
    );
    expect(element.textContent).toContain('—');
  });

  it('avisa de que no hay historial en lugar de dibujar el gráfico', async () => {
    const element = await render(aProduct(), []);

    expect(element.textContent).toContain('Todavía no hay historial de precio');
    expect(element.querySelector('app-price-chart')).toBeNull();
  });

  it('muestra un error si la API falla', async () => {
    const fixture = TestBed.createComponent(ProductTrendPage);
    fixture.detectChanges();
    httpMock
      .expectOne(`${API_BASE_URL}/products/1`)
      .flush(null, { status: 404, statusText: 'Not Found' });
    httpMock.match(`${API_BASE_URL}/products/1/history`);
    await fixture.whenStable();

    expect((fixture.nativeElement as HTMLElement).textContent).toContain(
      'No se pudo cargar el histórico de este producto.',
    );
  });
});
