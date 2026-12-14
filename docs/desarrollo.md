# Desarrollo

## Requisitos

- Java 25 (Temurin). Maven no hace falta: se usa el wrapper `api/mvnw`.
- Docker, para PostgreSQL en local y para las pruebas de integración (Testcontainers).
- Node.js 26 LTS y npm.

## Comandos

Desde la raíz del repositorio:

- Comando de pruebas: `make test`
- Comando de lint: `make lint`
- Comando de formato: `make format`
- Comando de verificación: `make verify`

`make test` ejecuta `./mvnw verify` en `api/` (formato con Spotless, compilación con `-Xlint:all,-serial -Werror`, pruebas unitarias, de integración y de arquitectura y cobertura con JaCoCo) y Vitest en `web/`. `make verify` añade el lint (Spotless en `api/`; ESLint y la comprobación de Prettier en `web/`) y la compilación de producción de `web/`. En `api/`, el formato es Palantir Java Format y en `web/`, Prettier; `make format` aplica los dos. La categoría de lint excluida (`serial`) se justifica en el `pom.xml`.

`web/` ejecuta sus pruebas con `NODE_OPTIONS=--no-experimental-webstorage`: desde Node 25, el `localStorage` propio de Node tapa el de jsdom y queda sin definir.

## Entorno local

| Servicio | Puerto | Notas |
|---|---|---|
| PostgreSQL | 5434 | `api/docker/docker-compose.yml`; 5434 para no chocar con otros PostgreSQL locales |
| API | 8080 | lee `api/.env` (copia de `api/.env.example`) |
| Web | 4200 | apunta a `http://localhost:8080/api/v1` |

Variables de la API (`api/.env.example`): conexión a la base de datos, servidor de correo (`MAIL_*`), remitente y destinatario de las alertas, frecuencia de consulta (`SCRAPING_CRON`), pausa mínima entre peticiones a un sitio, umbrales de alerta, `CORS_ORIGINS` (orígenes separados por comas) y `API_DOCS_ENABLED`. `DB_PASSWORD` no tiene valor por defecto: la API no arranca sin ella. Actuator solo publica `health`, y la documentación OpenAPI está desactivada por defecto; `api/.env.example` la activa para desarrollo local.

Imágenes Docker: `api/docker/Dockerfile` y `web/docker/Dockerfile` (Nginx; la URL de la API llega con el build arg `API_BASE_URL`).

## Cobertura

- Umbral: 100 % de líneas, ramas, funciones y sentencias en `api/` y `web/`, medido por el comando de pruebas.
- `api/`: JaCoCo (`jacoco:check` en `verify`) exige el 100 % de instrucciones, ramas, líneas y métodos. Exclusión: `ArgusApplication`, solo el arranque de Spring sin lógica.
- `web/`: Vitest con `@vitest/coverage-v8` y `coverageThresholds` al 100 % en `angular.json`. Exclusiones: `src/main.ts` y `src/app/app.config.ts` (arranque y registro de proveedores, sin lógica), `src/environments/**` (configuración) y `src/testing/**` (datos de prueba compartidos).

## Ramas y entornos

Gitflow simplificado: `main` (producción), `develop` (desarrollo) y ramas `feature/*`, `fix/*`, `chore/*` y `hotfix/*` integradas con `git merge --no-ff`.

- `main` → **producción**: sin desplegar todavía.
- `develop` → **desarrollo**: sin desplegar todavía.
- CI en GitHub Actions: un flujo por carpeta (`ci-api.yml`, `ci-web.yml`) que solo se ejecuta si cambia su parte, y que además construye su imagen Docker.
