# 0001 · Monorepo y stack

Fecha: 2026-12-14 · Estado: aceptada

## Contexto

Argus nació en dos repositorios, `argus-api` y `argus-web`, con historial, CI y versiones separados. Es un proyecto de portafolio con un solo desarrollador, y las directrices del workspace piden gitflow, cobertura del 100 %, verificación completa antes de integrar y documentación versionada por proyecto.

## Decisión

- Un único repositorio público, `argus`, con `api/` y `web/`, una sola versión por producto y un gitflow común.
- Se mantiene el stack: Spring Boot 4.1 con Java 25 y PostgreSQL en `api/`, y Angular en `web/`, igual que en linkly. La arquitectura hexagonal ya aísla lo que cambia (la fuente de precios, ver 0002).
- Se empieza con historial nuevo: los commits anteriores no seguían el formato de commits del workspace.
- Licencia MIT.

## Consecuencias

- El desarrollo local necesita Java 25, Docker y Node.js; el comando de pruebas ejecuta las dos suites.
- Un cambio que toque la API y la web va en una sola rama y una sola versión.
- Los repositorios `argus-api` y `argus-web` se retiran cuando este se publique.
