# Roadmap Técnico (3–6 meses)

Este roadmap se basa en el estado actual del proyecto y su arquitectura: API Gateway (Spring Cloud Gateway), microservicios de Orden, Pago y Notificación (Spring Boot WebFlux), Kafka, Redis, PostgreSQL (R2DBC) y MongoDB (Event Store). Prioriza seguridad, observabilidad, operabilidad y escalabilidad.

## Objetivos Estratégicos
- Fortalecer seguridad extremo a extremo (authZ/authN, secretos, TLS).
- Elevar observabilidad y trazabilidad (métricas, logs, tracing distribuido).
- Estandarizar CI/CD y despliegue en Kubernetes con prácticas SRE.
- Optimizar rendimiento y resiliencia (circuit breakers, retries, tuning de Kafka/DB).
- Formalizar estándares de código y gobernanza técnica (ADRs, checklists, guías).

## Fase 1 (Mes 0–1.5)
- Seguridad base:
  - Implementar `Spring Security` con JWT y roles por endpoint.
  - Externalizar secretos con `.env` + `docker secrets` y preparar `Kubernetes Secrets`.
  - Endurecer Gateway: CORS granular, rate limiting por cliente, validación de headers.
- Observabilidad E2E:
  - Integrar `Micrometer + Prometheus` y tableros en `Grafana` por servicio y E2E.
  - Incorporar `OpenTelemetry` para tracing distribuido (HTTP + Kafka).
  - Unificar `Correlation-ID` en gateways, servicios y consumidores Kafka.
- Calidad y pruebas:
  - Elevar cobertura con JaCoCo: dominio ≥70%, aplicación ≥60% (según ADR-007).
  - E2E con `Testcontainers` (Postgres/Mongo/Kafka/Redis) y pruebas de resiliencia.
- CI/CD inicial:
  - `GitHub Actions`: build, test, cobertura, SAST (OWASP DepCheck), docker build/push.
  - Publicación de imágenes con etiquetas semánticas; reportes de cobertura y calidad.
- Gobernanza:
  - Revisar/actualizar ADRs (e.g., ADR-004 Redis compartido, ADR-014 DB por servicio).
  - Documentar guías de estilo y checklist de PR.
 - Entrega confiable (Outbox) – Inicio:
   - Diseñar Outbox por servicio, definir contratos de eventos y esquema.
   - Construir `OutboxProcessor` básico con publicación transaccional a Kafka.
   - Métricas de backlog y tasa de procesamiento.

## Fase 2 (Mes 1.5–3)
- Despliegue en Kubernetes:
  - Manifests: `Deployment`, `Service`, `ConfigMap`, `Secret`, `Ingress`.
  - Liveness/Readiness, `HPA` por CPU/RAM y métricas de negocio.
  - Helm Charts para parametrización multi-entorno.
- Rendimiento y resiliencia:
  - Indexación y ajuste de consultas en Postgres/Mongo; tuning de pools R2DBC.
  - Tuning de Kafka (particiones por agregado, batch/linger, consumer groups).
  - Políticas de `Resilience4j`: circuit breakers, retries, timeouts por caso.
  - Pruebas de caos controlado (fallo de Kafka, DB, latencias).
- Datos y eventos:
  - Versionado de eventos (schema evolution) y contratos compatibles.
  - TTLs y namespaces en Redis por servicio; auditoría de claves y memory.
  - Estrategia de snapshots en Event Sourcing para agregados grandes.
 - Entrega confiable (Outbox) – Consolidación:
   - DLQ/Retry/Replayer para flujos fallidos y reproceso seguro.
   - Alerta por backlog y burn-rate del error budget (ver SLIs/SLOs).
   - Runbook operativo y tableros de monitoreo de Outbox/Kafka.

## Fase 3 (Mes 3–6)
- Operación avanzada:
  - Canary/Blue-Green deployment y rollback automatizado.
  - Multi-zona / DR plan y backups verificados (Postgres/Mongo/Kafka configs).
  - DORA metrics y prácticas SRE (SLOs operativos y de negocio).
- Seguridad avanzada:
  - mTLS interno, rotate de secretos, escaneo de imágenes, SBOM.
  - Auditoría y cumplimiento (logs de negocio, retención, acceso).
- Costos y eficiencia:
  - Rightsizing de recursos, auto-scaling por carga, optimización de storage.
  - Caching estratégico y precomputación de lecturas.
- Funcionalidad:
  - Nuevos flujos (devoluciones/reembolsos), plantillas de notificación, nuevos proveedores de pago.
 - Documentación y contratos:
   - Publicación de OpenAPI consolidado, versión de contratos de eventos y changelog.
   - Automatización de Postman Collection desde OpenAPI y rutas de Gateway.

## Hitos y Entregables
- Hito 1 (Fin Mes 1.5): Seguridad base + Observabilidad + CI/CD operativo.
- Hito 2 (Fin Mes 3): Kubernetes productivo + resiliencia + tuning performance.
- Hito 3 (Fin Mes 6): Operación avanzada + seguridad reforzada + eficiencia costos.

## Supuestos y Dependencias
- Acceso a repositorio y pipelines CI/CD; cuentas de contenedores (registry).
- Recursos para entornos de Kubernetes y observabilidad (Prom/Grafana).
- Disponibilidad de proveedores externos (pagos, correo/SMS) para pruebas.
- Alineación de ADRs y estándares (`docs/estandares-y-convenciones.md`).

## Riesgos y Mitigaciones
- Esquemas de eventos incompatibles → versionado y pruebas de contrato.
- Lag alto en Kafka por picos de carga → HPA, particiones y backpressure.
- Fugas de secretos → rotación, escaneo, vaults y SBOM.
- Costos de infraestructura → rightsizing, auto-scaling y optimización de storage.

## Métricas de Éxito
- SLOs de negocio cumplidos (ver `docs/slis-slos-negocio.md`).
- Reducción de MTTR, incremento de cobertura, lead time estable.
- Tasa de fallo por despliegue <5%; errores 5xx por debajo del umbral.