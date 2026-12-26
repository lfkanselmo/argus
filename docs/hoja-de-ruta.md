# Hoja de ruta

Avance del proyecto por versión (R-015). Casillas: `[ ]` pendiente, `[~]` en curso, `[!]` bloqueada y `[x]` hecha, es decir, integrada en `develop`; una versión con su etiqueta en `main` está publicada. `## Historial` solo crece: una entrada fechada por cada integración, tarea nueva, bloqueo o publicación.

## v0.1.0 · Seguimiento de precios

- [x] Calidad, cobertura y reloj inyectado en la API · `chore/calidad-api`
- [x] Limitador de consultas, alertas sin repetir y correcciones de borrado y actualización · `fix/limitador-scraping`
- [x] Reactivar productos · `feature/reactivar-producto`
- [x] Calidad web y Angular 22 · `chore/actualiza-angular-22`
- [x] Confirmación de borrado y carga diferida · `feature/confirmar-borrado`
- [x] Endurecimiento de producción, SSRF en los lectores y CORS · `chore/endurece-produccion`
- [x] Versión 0.1.0 · `chore/version-0.1.0`

## v0.2.0 · API oficial y directrices

- [!] Adaptador con la API oficial de MercadoLibre (ADR 0002) · `feature/api-mercadolibre` · bloqueada: registrar la aplicación de desarrollador y sus credenciales
- [ ] Spring Boot 4.1.3
- [ ] Observabilidad de extremo a extremo
- [ ] Manejo de errores con catálogo de códigos
- [ ] Decisión del nivel de auditoría
- [ ] Acciones de CI e imágenes Docker fijadas por SHA y escáner de dependencias de Maven

## Historial

- 2026-12-13 · Integrada `chore/calidad-api`: calidad, cobertura y reloj inyectado en la API
- 2026-12-13 · Integrada `fix/limitador-scraping`: limitador de consultas, alertas sin repetir y correcciones de borrado y actualización
- 2026-12-13 · Integrada `feature/reactivar-producto`: reactivar productos
- 2026-12-14 · Integrada `chore/actualiza-angular-22`: calidad web y Angular 22
- 2026-12-14 · Integrada `feature/confirmar-borrado`: confirmación de borrado y carga diferida
- 2026-12-14 · Integrada `chore/endurece-produccion`: endurecimiento de producción, SSRF en los lectores y CORS
- 2026-12-14 · Integrada `chore/version-0.1.0`: versión 0.1.0
- 2026-12-14 · Publicada v0.1.0
- 2026-12-26 · Bloqueada: adaptador con la API oficial de MercadoLibre (ADR 0002)
- 2026-12-26 · Hoja de ruta integrada en `develop`, con estados e historial (R-015)
