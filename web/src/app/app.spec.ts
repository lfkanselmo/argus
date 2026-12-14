import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { App } from './app';
import { routes } from './app.routes';

describe('App', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [App],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter(routes)],
    }).compileComponents();
  });

  it('marca como activo el enlace de la sección actual', async () => {
    const fixture = TestBed.createComponent(App);
    await TestBed.inject(Router).navigateByUrl('/alerts');
    await fixture.whenStable();

    const active = (fixture.nativeElement as HTMLElement).querySelector('.links a.active');
    expect(active?.textContent).toBe('Alertas');
  });

  it('redirige las rutas desconocidas a la lista de productos', async () => {
    const router = TestBed.inject(Router);

    await router.navigateByUrl('/no-existe');

    expect(router.url).toBe('/');
  });
});
