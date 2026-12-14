import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { API_BASE_URL } from '../../core/config/api.config';
import { Product } from '../../core/models/product.model';
import { aProduct } from '../../../testing/product-fixture';
import { ProductsPage } from './products-page';

const PRODUCTS = `${API_BASE_URL}/products`;

describe('ProductsPage', () => {
  let httpMock: HttpTestingController;
  let fixture: ComponentFixture<ProductsPage>;
  let element: HTMLElement;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ProductsPage],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    }).compileComponents();
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  async function render(products: Product[]): Promise<void> {
    fixture = TestBed.createComponent(ProductsPage);
    fixture.detectChanges();
    httpMock.expectOne(PRODUCTS).flush(products);
    await fixture.whenStable();
    element = fixture.nativeElement as HTMLElement;
  }

  function type(label: string, value: string): void {
    const input = Array.from(element.querySelectorAll('app-input-field'))
      .find((field) => field.querySelector('label')?.textContent === label)
      ?.querySelector('input');
    if (!input) {
      throw new Error(`No hay ningún campo con la etiqueta "${label}"`);
    }
    input.value = value;
    input.dispatchEvent(new Event('input'));
  }

  async function submit(): Promise<void> {
    element.querySelector('form')?.dispatchEvent(new Event('submit'));
    await fixture.whenStable();
  }

  function cardButton(text: string, cardIndex = 0): HTMLButtonElement {
    const card = element.querySelectorAll('app-product-card')[cardIndex];
    return Array.from(card.querySelectorAll('button')).find(
      (button) => button.textContent?.trim() === text,
    ) as HTMLButtonElement;
  }

  async function deleteCard(cardIndex = 0): Promise<void> {
    cardButton('Eliminar', cardIndex).click();
    await fixture.whenStable();
    cardButton('Sí, eliminar', cardIndex).click();
  }

  it('muestra el estado vacío cuando la API no tiene productos', async () => {
    await render([]);

    expect(element.textContent).toContain('Todavía no sigues ningún producto');
  });

  it('muestra un mensaje de error si la API no responde', async () => {
    fixture = TestBed.createComponent(ProductsPage);
    fixture.detectChanges();
    httpMock.expectOne(PRODUCTS).flush(null, { status: 500, statusText: 'Server Error' });
    await fixture.whenStable();

    expect((fixture.nativeElement as HTMLElement).textContent).toContain(
      'No se pudo cargar la lista de productos. ¿Está en marcha la API?',
    );
  });

  it('renderiza una tarjeta por cada producto recibido', async () => {
    await render([aProduct({ id: 1 }), aProduct({ id: 2 })]);

    expect(element.querySelectorAll('app-product-card').length).toBe(2);
  });

  it('exige la URL antes de enviar el formulario', async () => {
    await render([]);

    type('URL del producto', '   ');
    await submit();

    expect(element.querySelector('.form-error')?.textContent).toBe(
      'La URL del producto es obligatoria.',
    );
    httpMock.expectNone({ method: 'POST', url: PRODUCTS });
  });

  async function fillAndSubmitNewProduct(): Promise<void> {
    type('URL del producto', ' https://articulo.mercadolibre.com.co/MCO-2 ');
    type('Nombre (opcional)', ' Casco ');
    type('Precio objetivo (opcional)', '150000');
    await submit();
  }

  function submitLabel(): string | undefined {
    return element.querySelector('button[type="submit"]')?.textContent?.trim();
  }

  it('envía la URL y el nombre sin espacios y el precio objetivo como número', async () => {
    await render([]);

    await fillAndSubmitNewProduct();

    const request = httpMock.expectOne({ method: 'POST', url: PRODUCTS });
    expect(request.request.body).toEqual({
      url: 'https://articulo.mercadolibre.com.co/MCO-2',
      name: 'Casco',
      targetPrice: 150000,
    });
    request.flush(aProduct());
  });

  it('indica que está guardando mientras espera a la API', async () => {
    await render([]);

    await fillAndSubmitNewProduct();

    expect(submitLabel()).toBe('Guardando…');
    httpMock.expectOne({ method: 'POST', url: PRODUCTS }).flush(aProduct());
  });

  it('pone primero el producto creado y limpia el formulario', async () => {
    await render([aProduct({ id: 1 })]);
    await fillAndSubmitNewProduct();

    httpMock.expectOne({ method: 'POST', url: PRODUCTS }).flush(aProduct({ id: 2, name: 'Casco' }));
    await fixture.whenStable();

    expect(element.querySelector('app-product-card .name')?.textContent).toBe('Casco');
    expect(Array.from(element.querySelectorAll('input')).map((input) => input.value)).toEqual([
      '',
      '',
      '',
    ]);
    expect(submitLabel()).toBe('Seguir producto');
  });

  it('crea el producto sin nombre ni precio objetivo si se dejan vacíos', async () => {
    await render([]);
    type('URL del producto', 'https://articulo.mercadolibre.com.co/MCO-2');

    await submit();

    const request = httpMock.expectOne({ method: 'POST', url: PRODUCTS });
    expect(request.request.body).toEqual({
      url: 'https://articulo.mercadolibre.com.co/MCO-2',
      name: undefined,
      targetPrice: undefined,
    });
    request.flush(aProduct());
  });

  it('muestra el mensaje de la API si rechaza el producto', async () => {
    await render([]);
    type('URL del producto', 'https://otro-sitio.com/x');

    await submit();
    httpMock
      .expectOne({ method: 'POST', url: PRODUCTS })
      .flush({ message: 'Sitio no soportado' }, { status: 422, statusText: 'Unprocessable' });
    await fixture.whenStable();

    expect(element.querySelector('.form-error')?.textContent).toBe('Sitio no soportado');
  });

  it('muestra un mensaje genérico si la API falla sin explicación', async () => {
    await render([]);
    type('URL del producto', 'https://articulo.mercadolibre.com.co/MCO-2');

    await submit();
    httpMock
      .expectOne({ method: 'POST', url: PRODUCTS })
      .flush(null, { status: 500, statusText: 'Server Error' });
    await fixture.whenStable();

    expect(element.querySelector('.form-error')?.textContent).toBe(
      'No se pudo seguir el producto. Inténtalo de nuevo.',
    );
  });

  it('pausa un producto y actualiza solo su tarjeta', async () => {
    await render([aProduct({ id: 1 }), aProduct({ id: 2 })]);

    cardButton('Pausar', 1).click();
    const request = httpMock.expectOne({ method: 'PATCH', url: `${PRODUCTS}/2` });
    expect(request.request.body).toEqual({ active: false });
    request.flush(aProduct({ id: 2, active: false }));
    await fixture.whenStable();

    expect(cardButton('Pausar', 0)).toBeDefined();
    expect(cardButton('Reactivar', 1)).toBeDefined();
  });

  it('reactiva un producto pausado', async () => {
    await render([aProduct({ active: false })]);

    cardButton('Reactivar').click();

    const request = httpMock.expectOne({ method: 'PATCH', url: `${PRODUCTS}/1` });
    expect(request.request.body).toEqual({ active: true });
    request.flush(aProduct());
  });

  it('avisa si no puede actualizar un producto', async () => {
    await render([aProduct()]);

    cardButton('Pausar').click();
    httpMock
      .expectOne({ method: 'PATCH', url: `${PRODUCTS}/1` })
      .flush(null, { status: 500, statusText: 'Server Error' });
    await fixture.whenStable();

    expect(element.textContent).toContain('No se pudo actualizar el producto.');
  });

  it('elimina un producto de la lista', async () => {
    await render([aProduct({ id: 1 }), aProduct({ id: 2, name: 'Casco' })]);

    await deleteCard(0);
    httpMock.expectOne({ method: 'DELETE', url: `${PRODUCTS}/1` }).flush(null);
    await fixture.whenStable();

    const names = Array.from(element.querySelectorAll('app-product-card .name')).map(
      (name) => name.textContent,
    );
    expect(names).toEqual(['Casco']);
  });

  it('avisa si no puede eliminar un producto', async () => {
    await render([aProduct()]);

    await deleteCard();
    httpMock
      .expectOne({ method: 'DELETE', url: `${PRODUCTS}/1` })
      .flush(null, { status: 500, statusText: 'Server Error' });
    await fixture.whenStable();

    expect(element.textContent).toContain('No se pudo eliminar el producto.');
  });
});
