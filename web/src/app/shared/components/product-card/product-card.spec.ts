import { ComponentFixture, TestBed } from '@angular/core/testing';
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

function button(element: HTMLElement, text: string): HTMLButtonElement {
  const found = Array.from(element.querySelectorAll('button')).find(
    (candidate) => candidate.textContent?.trim() === text,
  );
  if (!found) {
    throw new Error(`No hay ningún botón "${text}"`);
  }
  return found;
}

async function askToDelete(fixture: ComponentFixture<ProductCard>, element: HTMLElement) {
  button(element, 'Eliminar').click();
  await fixture.whenStable();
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

  it('pide confirmación antes de eliminar', async () => {
    const { element, fixture } = await renderCard(aProduct());
    const deleteRequested = vi.fn();
    fixture.componentInstance.deleteRequested.subscribe(deleteRequested);

    await askToDelete(fixture, element);

    expect(deleteRequested).not.toHaveBeenCalled();
    expect(element.querySelector('.confirm-text')?.textContent?.trim()).toBe(
      '¿Eliminar también su historial y sus alertas?',
    );
  });

  it('lleva el foco a cancelar y asocia la pregunta a las opciones', async () => {
    const { element, fixture } = await renderCard(aProduct());

    await askToDelete(fixture, element);

    const group = element.querySelector('[role="group"]');
    const question = element.querySelector('.confirm-text');
    expect(document.activeElement).toBe(button(element, 'Cancelar'));
    expect(group?.getAttribute('aria-labelledby')).toBe(question?.id);
  });

  it('avisa una sola vez cuando se confirma la eliminación', async () => {
    const { element, fixture } = await renderCard(aProduct());
    const deleteRequested = vi.fn();
    fixture.componentInstance.deleteRequested.subscribe(deleteRequested);
    await askToDelete(fixture, element);

    button(element, 'Sí, eliminar').click();
    await fixture.whenStable();

    expect(deleteRequested).toHaveBeenCalledOnce();
    expect(element.querySelector('.confirm-text')).toBeNull();
  });

  it('devuelve el foco a eliminar tras confirmar, por si el borrado falla', async () => {
    const { element, fixture } = await renderCard(aProduct());
    await askToDelete(fixture, element);

    button(element, 'Sí, eliminar').click();
    await fixture.whenStable();

    expect(document.activeElement).toBe(button(element, 'Eliminar'));
  });

  it('vuelve a las acciones normales si se cancela la eliminación', async () => {
    const { element, fixture } = await renderCard(aProduct());
    const deleteRequested = vi.fn();
    fixture.componentInstance.deleteRequested.subscribe(deleteRequested);
    await askToDelete(fixture, element);

    button(element, 'Cancelar').click();
    await fixture.whenStable();

    expect(deleteRequested).not.toHaveBeenCalled();
    expect(element.querySelector('.confirm-text')).toBeNull();
    expect(document.activeElement).toBe(button(element, 'Eliminar'));
  });
});
