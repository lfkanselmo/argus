# Argus

Seguimiento de precios de MercadoLibre: consulta cada 6 horas los productos que sigues, guarda el histórico de precios y avisa por correo cuando uno baja de tu precio objetivo o cae de golpe.

| Parte | Stack |
|---|---|
| [`api/`](api/) | Java 25, Spring Boot 4.1, PostgreSQL 18, Flyway, Resilience4j, Jsoup, correo con Thymeleaf; arquitectura hexagonal verificada con ArchUnit |
| [`web/`](web/) | Angular 22 standalone con Signals y ECharts |

- Arquitectura y decisiones de diseño: [docs/arquitectura.md](docs/arquitectura.md)
- Desarrollo (requisitos, comandos, cobertura, ramas y entornos): [docs/desarrollo.md](docs/desarrollo.md)
- Decisiones: [docs/decisiones/](docs/decisiones/)

## Inicio rápido

```bash
docker compose -f api/docker/docker-compose.yml up -d   # PostgreSQL en el puerto 5434
cp api/.env.example api/.env
(cd api && ./mvnw spring-boot:run)                       # API en http://localhost:8080
(cd web && npm ci && npm start)                          # Web en http://localhost:4200
```

## API

| Método y ruta | Descripción |
|---|---|
| `POST /api/v1/products` | Empieza a seguir un producto (`url`, `name` y `targetPrice` opcional) |
| `GET /api/v1/products` | Productos seguidos |
| `GET /api/v1/products/{id}` | Detalle de un producto |
| `GET /api/v1/products/{id}/history?from=&to=` | Histórico de precios en un intervalo |
| `PATCH /api/v1/products/{id}` | Cambia el precio objetivo, pausa el seguimiento (`active: false`) o lo reanuda (`active: true`) |
| `DELETE /api/v1/products/{id}` | Deja de seguir el producto y borra su histórico de precios y sus alertas |
| `GET /api/v1/alerts` | Alertas emitidas |

Documentación OpenAPI en `http://localhost:8080/swagger-ui.html` cuando `API_DOCS_ENABLED=true` (activado en `api/.env.example`, desactivado por defecto).

La API no tiene autenticación: es una herramienta de uso personal. Mantenla en local o detrás de un proxy con autenticación; no la expongas directamente a internet.

## Licencia

[MIT](LICENSE)
