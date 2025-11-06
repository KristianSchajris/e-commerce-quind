# Checklist de Code Review

Usar esta lista para validar PRs antes de aprobar.

## Arquitectura y Dominio
- Respeta límites de capa (domain, application, infrastructure, web).
- Agregados y VO inmutables; reglas de negocio claras.
- Puertos/adaptadores: dependencias apuntan hacia el dominio.

## Reactivo y Rendimiento
- Uso correcto de `Mono/Flux` sin bloqueos (`block()` prohibido en flujo reactor).
- Backpressure y timeouts configurados donde aplica.
- Consultas optimizadas; índices en Postgres/Mongo.

## Resiliencia y Eventos
- Circuit breakers/retries con `Resilience4j` adecuados.
- Idempotencia en consumidores/eventos; versionado de eventos previsto.
- Manejo de errores y compensaciones (Adr-003) correcto.

### Outbox y Entrega Confiable
- Outbox Pattern implementado donde aplique: entidad, repositorio y procesador.
- Publicación transaccional: cambios de negocio + registro en outbox en una unidad.
- Retries y backoff para reintentos; marca de estado (`PENDING/PROCESSED/FAILED`).
- Monitoreo: métricas de tamaño de cola, tasa de procesados, latencia.

## Seguridad
- Autenticación/Autorización implementadas; validación de entrada.
- Secretes no hardcodeados; configuración externalizada.
- Logs sin datos sensibles.

### Superficie y Cumplimiento
- Validación de DTOs (`@Valid`) y sanitización de entrada.
- Headers y CORS según gateway; evitar exposición de `Server`/`X-Powered-By`.
- Dependencias auditadas (OWASP/Dependabot); CVEs críticos bloquean merge.

## Observabilidad
- `Correlation-ID` propagado y log JSON estructurado.
- Métricas de negocio y técnicas expuestas; health checks.

### Trazabilidad
- `X-Correlation-Id` requerido en endpoints públicos; generar si falta en capa web.
- Enriquecer logs con `orderId`, `paymentId` y estado de la transacción.
- Exportar métricas en `/actuator/prometheus` (scrape listo).

## Pruebas y Docs
- Tests unitarios/integración suficientes; StepVerifier en flujos reactivos.
- Cobertura adecuada (JaCoCo); excluye DTOs/config cuando aplique.
- OpenAPI actualizado y Postman reflejado.

### E2E y Contratos
- Mínimo 5 pruebas E2E cubriendo flujos principales.
- Contratos de eventos versionados y compatibles; esquemas documentados.
- Verificar consistencia REST/eventos y propagación de `Correlation-ID`.

## Operabilidad
- Dockerfiles optimizados (capas); compose actualizado.
- Preparación para Kubernetes (probes, resources) si aplica.

### Deploy y Config
- Puertos según ADR-010; readiness/liveness correctos.
- Variables y secretos gestionados vía `.env`/K8s Secrets.
- Observabilidad y alertas configuradas (SLIs/SLOs en `docs/slis-slos-negocio.md`).