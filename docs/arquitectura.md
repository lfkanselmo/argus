# Arquitectura

Monorepo con dos aplicaciones independientes que se comunican por HTTP/JSON (ver [0001 · Monorepo y stack](decisiones/0001-monorepo-y-stack.md)).

```
api/   backend Spring Boot, arquitectura hexagonal
web/   SPA Angular que consume la API
docs/  documentación y decisiones
```

## api: hexagonal

```
com.argus.domain/          modelos (Product, PriceRecord, PriceAlert…), excepciones y puertos (repositorios, fuente de precios, notificación)
com.argus.application/     casos de uso: seguimiento de productos, ciclo de consulta, análisis de precios y alertas; DTO
com.argus.infrastructure/  adaptadores: controladores REST, JPA, fuentes de precios, cliente HTTP resiliente, correo y planificador
```

Regla de dependencias: `infrastructure → application → domain`; `domain` solo usa la librería estándar. `HexagonalArchitectureTest` (ArchUnit) hace fallar la suite si se rompe.

Decisiones de diseño:

- **Fuentes de precios intercambiables:** cada sitio es un adaptador de `PriceScraperPort` que declara qué URLs admite; `ScraperResolver` elige el adaptador por URL. Como las URL las da el usuario, `SiteUrlPolicy` solo admite `https` en el puerto por defecto, sin credenciales y en el dominio exacto del sitio o en sus subdominios, y el cliente HTTP de los lectores (`ScraperHttpConfig`) no sigue redirecciones: así la api no puede acabar consultando hosts internos (SSRF). Limitación conocida: una URL que redirige, aunque sea dentro del mismo sitio, se registra como error de red, así que hay que dar la URL definitiva del producto. Hoy hay dos: MercadoLibre (lectura del HTML) y `books.toscrape.com` (sitio de práctica, para la demo). MercadoLibre pasa a su API oficial según [0002 · API oficial de MercadoLibre](decisiones/0002-api-oficial-de-mercadolibre.md).
- **Ciclo de consulta:** un `@Scheduled` (cada 6 horas por defecto) procesa los productos activos en hilos virtuales: un hilo por sitio, que recorre en serie los productos de ese sitio para que cada uno espere su turno en el limitador en vez de caducar. El fallo de un producto no detiene el resto.
- **Resiliencia:** cada sitio tiene su limitador de peticiones, reintentos con espera exponencial y circuit breaker (Resilience4j).
- **Alertas:** cada vez que el precio cruza a la baja el precio objetivo (no en cada ciclo mientras siga por debajo; subir el objetivo por encima del precio actual no avisa, porque no hay cruce y el precio ya se ve en el panel) o cae de golpe respecto al último precio válido (15 % por defecto), y aviso cuando un producto acumula varios fallos de lectura seguidos. Se guardan con la hora de la consulta de precio que las provoca (el hecho observado, no el momento del aviso) y se envían por correo con plantillas Thymeleaf.

## web: por funcionalidades

```
src/app/core/      configuración, modelos y servicios de la API
src/app/features/  productos, evolución del precio de un producto y alertas
src/app/shared/    componentes base (Button, Card, InputField, ProductCard, PriceChart)
```

Componentes standalone con Signals y la detección de cambios OnPush (la predeterminada desde Angular 22, que obliga a notificar los cambios de estado con signals), sin NgRx ni Angular Material. `HttpClient` usa `fetch`, el backend predeterminado. La lista de productos va en la carga inicial; el historial y las alertas se cargan bajo demanda (`loadComponent`), así que ECharts solo se descarga al abrir el historial de un producto. La URL de la API se fija en tiempo de compilación (`src/environments`).

## Convenciones propias

- Código en inglés; textos de la interfaz y documentación en español.
- Pruebas junto al código en `web/` (`*.spec.ts`), con los datos de ejemplo compartidos en `src/testing/`; en `api/`, espejo de paquetes en `src/test/java`.
- En `web/`, las pruebas sustituyen ECharts con `vi.mock` (jsdom no tiene canvas) y el reloj del navegador con `vi.setSystemTime`.
- Las pruebas de integración de `api/` levantan su propio PostgreSQL con Testcontainers; la lectura de precios se prueba con páginas HTML guardadas en `src/test/resources/fixtures`, sin llamadas reales.
- En `api/`, la hora actual sale siempre del `java.time.Clock` inyectado (`ClockConfig`), nunca de `Instant.now()` sin reloj; el dominio recibe la hora como parámetro y las pruebas usan `Clock.fixed` o una hora constante. `Clock` hace de puerto del reloj: es una abstracción estándar y sustituible, así que no se crea un puerto propio (YAGNI).
