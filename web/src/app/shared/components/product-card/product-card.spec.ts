import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { Product } from '../../../core/models/product.model';
import { aProduct } from '../../../../testing/product-fixture';
import { ProductCard } from './product-card';

const NOW = new Date('2026-09-10T12:00:00Z');
const HOUR_MS = 3_600_000;

function hoursAgo(hours: number): string {
  return new Date(NOW.getTime() - hours * HOUR_MS).toISOString();
}

async function renderCard(product: Product) {
  const fixture = TestBed.createComponent(ProductCard);
  fixture.componentRef.setInput('product', product);
  await fixture.whenStable();
  const element = fixture.nativeElement as HTMLElement;
  return { fixture, element, text: element.textContent ?? '' };
}

describe('ProductCard', () => {
  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideRouter([])] });
    vi.useFakeTimers({ toFake: ['Date'] });
    vi.setSystemTime(NOW);
  });

  afterEach(() => {
    vi.useRealTimers();
  });

  it('muestra el nombre, el sitio, el precio y el objetivo', async () => {
    const { element, text } = await renderCard(aProduct({ siteKey: 'books-to-scrape' }));

    expect(text).toContain('Guantes moto Suomy');
    expect(element.querySelector('.monogram')?.textContent).toBe('BT');
    expect(element.querySelector('.site-label')?.textContent).toBe('Books To Scrape');
    expect(element.querySelector('.price-now')?.textContent).toBe('$172.500');
    expect(element.querySelector('.target')?.textContent).toContain('$180.000');
  });

  it('usa la URL cuando el producto no tiene nombre', async () => {
    const { element } = await renderCard(aProduct({ name: null }));

    expect(element.querySelector('.name')?.textContent).toBe(
      'https://articulo.mercadolibre.com.co/MCO-1',
    );
  });

  it('muestra un guion sin precio y oculta el objetivo si no hay', async () => {
    const { element } = await renderCard(aProduct({ lastPrice: null, targetPrice: null }));

    expect(element.querySelector('.price-now')?.textContent).toBe('—');
    expect(element.querySelector('.target')).toBeNull();
  });

  it.each([
    [null, 'Sin revisar todavía'],
    [hoursAgo(0.25), 'hace menos de 1 h'],
    [hoursAgo(5), 'hace 5 h'],
    [hoursAgo(48), 'hace 2 d'],
  ])('describe la última revisión %s como "%s"', async (lastCheckedAt, label) => {
    const { element } = await renderCard(aProduct({ lastCheckedAt }));

    expect(element.querySelector('.updated')?.textContent).toBe(label);
  });

  it('ofrece pausar un producto activo', async () => {
    const { element } = await renderCard(aProduct());

    expect(element.querySelector('.status-pill')?.textContent?.trim()).toBe('Activo');
    expect(element.querySelector('.action:not(.action-danger)')?.textContent?.trim()).toBe(
      'Pausar',
    );
  });

  it('avisa cuando se pide pausar o reactivar', async () => {
    const { element, fixture } = await renderCard(aProduct());
    const pauseToggle = vi.fn();
    fixture.componentInstance.pauseToggle.subscribe(pauseToggle);

    element.querySelector<HTMLButtonElement>('.action:not(.action-danger)')?.click();

    expect(pauseToggle).toHaveBeenCalledOnce();
  });

  it('ofrece reactivar un producto pausado', async () => {
    const { element } = await renderCard(aProduct({ active: false }));

    expect(element.querySelector('.status-pill')?.textContent?.trim()).toBe('Pausado');
    expect(element.querySelector('.action:not(.action-danger)')?.textContent?.trim()).toBe(
      'Reactivar',
    );
  });

  function button(element: HTMLElement, text: string): HTMLButtonElement | undefined {
    return Array.from(element.querySelectorAll('button')).find(
      (candidate) => candidate.textContent?.trim() === text,
    );
  }

  it('pide confirmación antes de eliminar', async () => {
    const { element, fixture } = await renderCard(aProduct());
    const deleteRequested = vi.fn();
    fixture.componentInstance.deleteRequested.subscribe(deleteRequested);

    button(element, 'Eliminar')?.click();
    await fixture.whenStable();

    expect(deleteRequested).not.toHaveBeenCalled();
    expect(element.querySelector('.confirm-text')?.textContent).toBe(
      '¿Eliminar también su historial y sus alertas?',
    );
  });

  it('avisa cuando se confirma la eliminación', async () => {
    const { element, fixture } = await renderCard(aProduct());
    const deleteRequested = vi.fn();
    fixture.componentInstance.deleteRequested.subscribe(deleteRequested);
    button(element, 'Eliminar')?.click();
    await fixture.whenStable();

    button(element, 'Sí, eliminar')?.click();

    expect(deleteRequested).toHaveBeenCalledOnce();
  });

  it('vuelve a las acciones normales si se cancela la eliminación', async () => {
    const { element, fixture } = await renderCard(aProduct());
    const deleteRequested = vi.fn();
    fixture.componentInstance.deleteRequested.subscribe(deleteRequested);
    button(element, 'Eliminar')?.click();
    await fixture.whenStable();

    button(element, 'Cancelar')?.click();
    await fixture.whenStable();

    expect(deleteRequested).not.toHaveBeenCalled();
    expect(element.querySelector('.confirm-text')).toBeNull();
    expect(button(element, 'Pausar')).toBeDefined();
  });
});
