# Deuda Técnica y Plan de Remediación

Basado en el análisis del repositorio y documentación (README, ADRs, docker-compose, scripts), se identifican las siguientes áreas:

## Hallazgos
- Redis compartido (ADR-004): correcto con aislamiento por namespace/DB index, requiere monitoreo de memoria y claves.
- Database-per-service (ADR-014 Rechazado compartir): alineado; verificar consistencia entre diagramas y compose.
- Observabilidad: Actuator y Micrometer presentes; dashboards Grafana y tracing distribuido pendientes.
- Seguridad: Falta implementación completa de `Spring Security` (JWT, roles, políticas en Gateway).
- CI/CD: No se observan pipelines definidos; presencia de scripts de testing pero falta automatización.
- Kubernetes: Manifests referenciados como valor agregado, aún por crear/estandarizar.
- Versionado de eventos: Falta especificación de evolución de schema y compatibilidad.
- Estándares y convenciones: No centralizados aún en un documento dedicado.
- Documentación: Muy completa, requiere índice y enlaces cruzados actualizados.

## Riesgos
- Cuellos de botella en Redis compartido si no se gestionan namespaces/TTLs.
- Falta de tracing complica diagnóstico de latencia inter-servicios.
- Ausencia de CI/CD puede introducir variabilidad operativa.
- Seguridad incompleta en Gateway/endpoints expone superficie de ataque.

## Plan de Remediación (priorizado)
1. Seguridad Base (Alta prioridad, 2–3 semanas)
   - Añadir `Spring Security` con JWT y roles; endurecer Gateway.
   - Externalizar secretos y configurar rotación.
2. Observabilidad (Alta, 2 semanas)
   - Prometheus + Grafana; paneles por servicio y E2E.
   - OpenTelemetry para traces; propagación de `Correlation-ID` uniforme.
3. CI/CD (Alta, 1–2 semanas)
   - `GitHub Actions`: build, tests, cobertura, contenedores, escaneo.
   - Política de ramas y revisión obligatoria; releases semánticos.
4. Kubernetes (Media, 2–3 semanas)
   - Manifests y Helm; health probes; HPA; Secrets/ConfigMaps.
5. Eventos y datos (Media, 2 semanas)
   - Versionado de eventos; snapshots; TTLs en Redis por clave y servicio.
6. Estándares (Media, 1 semana)
   - Publicar guías de código, checklist y convenciones.
7. Consistencia eventual con Outbox (Alta, 2 semanas)
   - Implementar `OutboxEventRepository` (R2DBC) en `order-service`, `payment-service`, `notification-service`.
   - Crear `OutboxProcessor` con lectura paginada de eventos `PENDING/FAILED`, reintentos y limpieza de `PROCESSED` antiguos.
   - Integrar persistencia transaccional del `OutboxEvent` junto con actualizaciones del agregado; publicar a Kafka desde el procesador.
   - Añadir métricas y logs para tasas de publicación, reintentos y errores.

8. Pruebas end-to-end de flujos principales (Alta, 1–2 semanas)
   - Añadir mínimo 5 pruebas E2E: creación/confirmación/cancelación de orden, pago exitoso/fallido, notificación.
   - Verificar propagación de `Correlation-ID`, consistencia entre REST y eventos (ADR-007) y estados de orden (ADR-004).
   - Medir latencia P95/P99 y fiabilidad de publicación de eventos con outbox.

9. Fortalecimiento de contrato de eventos (Media, 1 semana)
   - Especificar esquema y versionado de eventos de dominio; guías de compatibilidad.
   - Añadir validación de esquema (ej. JSON Schema) y pruebas de compatibilidad hacia atrás.

10. Documentación de operación de Outbox (Media, 1 semana)
   - Runbook para recuperación ante fallos: reprocesamiento, monitoreo y limpieza.
   - Dashboards y alertas específicas (lag de outbox, tasa de fallos, tiempo en `PENDING`).

## Métricas de seguimiento
- Cobertura JaCoCo; errores 5xx; latencia P95/P99; lag en Kafka.
- Cumplimiento de SLOs (ver `docs/slis-slos-negocio.md`).
- Tiempo de ciclo CI/CD; tasa de rollback/failed deploy.