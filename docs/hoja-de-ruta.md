# Hoja de ruta

Avance del proyecto por versión. Cada tarea marcada `[x]` está integrada en `develop`; una versión con su etiqueta en `main` está publicada. Formato: `- [ ] Tarea · \`rama\` · bloqueada: motivo` (la rama y el bloqueo son opcionales).

## v0.1.0 · Seguimiento de precios

- [x] Calidad, cobertura y reloj inyectado en la API · `chore/calidad-api`
- [x] Limitador de consultas, alertas sin repetir y correcciones de borrado y actualización · `fix/limitador-scraping`
- [x] Reactivar productos · `feature/reactivar-producto`
- [x] Calidad web y Angular 22 · `chore/actualiza-angular-22`
- [x] Confirmación de borrado y carga diferida · `feature/confirmar-borrado`
- [x] Endurecimiento de producción, SSRF en los lectores y CORS · `chore/endurece-produccion`
- [x] Versión 0.1.0 · `chore/version-0.1.0`

## v0.2.0 · API oficial y directrices

- [ ] Adaptador con la API oficial de MercadoLibre (ADR 0002) · `feature/api-mercadolibre` · bloqueada: registrar la aplicación de desarrollador y sus credenciales
- [ ] Spring Boot 4.1.3
- [ ] Observabilidad de extremo a extremo
- [ ] Manejo de errores con catálogo de códigos
- [ ] Decisión del nivel de auditoría
- [ ] Acciones de CI e imágenes Docker fijadas por SHA y escáner de dependencias de Maven
