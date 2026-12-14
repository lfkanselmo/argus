import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { aProduct } from '../../../testing/product-fixture';
import { API_BASE_URL } from '../config/api.config';
import { ProductService } from './product.service';

const PRODUCTS = `${API_BASE_URL}/products`;

describe('ProductService', () => {
  let service: ProductService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(ProductService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('pide un producto por su id', () => {
    let received: unknown;
    service.getById(1).subscribe((product) => (received = product));

    httpMock.expectOne({ method: 'GET', url: `${PRODUCTS}/1` }).flush(aProduct());

    expect(received).toEqual(aProduct());
  });

  it('pide el histórico de un producto', () => {
    service.history(1).subscribe();

    httpMock.expectOne({ method: 'GET', url: `${PRODUCTS}/1/history` }).flush([]);
  });

  it('crea un producto con un POST', () => {
    service.create({ url: 'https://x', targetPrice: 10 }).subscribe();

    const request = httpMock.expectOne({ method: 'POST', url: PRODUCTS });
    expect(request.request.body).toEqual({ url: 'https://x', targetPrice: 10 });
    request.flush(aProduct());
  });

  it('actualiza un producto con un PATCH', () => {
    service.update(1, { active: false }).subscribe();

    const request = httpMock.expectOne({ method: 'PATCH', url: `${PRODUCTS}/1` });
    expect(request.request.body).toEqual({ active: false });
    request.flush(aProduct({ active: false }));
  });

  it('elimina un producto con un DELETE', () => {
    service.remove(1).subscribe();

    httpMock.expectOne({ method: 'DELETE', url: `${PRODUCTS}/1` }).flush(null);
  });
});
