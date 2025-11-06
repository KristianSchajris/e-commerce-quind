# Onboarding para Nuevos Desarrolladores

## Objetivo
Integrar rápidamente a desarrolladores al stack y prácticas del proyecto, habilitando contribuciones seguras y de calidad.

## Prerrequisitos
- JDK 21, Maven 3.9+, Docker/Docker Compose.
- IDE con soporte para Java/Reactive (IntelliJ/VSCode).
- Conocimientos básicos de Spring Boot, WebFlux, Kafka, R2DBC, MongoDB.

## Pasos de Setup
- Clonar repo y configurar `.env` desde `.env.example`.
- Compilar servicios (opcional): `mvn -q -DskipTests -pl api-gateway,order-service,payment-service,notification-service -am package`.
- Levantar infraestructura: `docker compose up -d --build`.
- Verificar salud: `curl :8080/actuator/health`, `:8081/actuator/health`, `:8082/actuator/health`, `:8083/actuator/health`.
- Ejecutar tests: `mvn -q -T 1C -DskipIT=false test` por módulo.
- Importar Postman: `docs/api/postman-collection.json` (usa `X-Correlation-Id` autogenerado y variables `baseUrl*`).

## Lecturas Iniciales
- `README.md` (arquitectura y stack).
- ADRs clave: 001 Clean Architecture, 002 Kafka, 003 Error Handling, 004 Redis, 005 Health/Metrics, 014 DB per service, 015 Event Sourcing.
- Diagramas en `docs/architecture/`.
- APIs en `docs/api/`.

### Puntos de atención
- ADR-009 Event Sourcing/Outbox: estratégicamente implementado; revisar repositorio/procesador de Outbox.
- ADR-010 Puertos de servicio: Gateway 8080, Order 8081, Payment 8082, Notification 8083.
- `Correlation-ID`: obligatorio en requests; trazabilidad en eventos y logs.

## Flujo de Trabajo
- Branching: `feature/*`, `fix/*`, `chore/*`.
- Commits: Conventional Commits (`feat:`, `fix:`, `refactor:`, `docs:`...).
- PRs: descripción clara, checklist de calidad, tests, actualización de docs.
- Revisión por pares obligatoria; CI/CD debe pasar.

### Checklist de PR (resumen)
- OpenAPI actualizado y colección Postman reflejada.
- Logs con `Correlation-ID`; errores conformes a ADR-003.
- Outbox (si aplica): transacción + registro, procesador, métricas.

## Tarea de Inicio (hands-on)
- Agregar un endpoint de lectura en `order-service` con cache Redis ttl=30m.
- Pruebas unitarias del caso de uso y StepVerifier para la ruta reactiva.
- Métrica custom `order.read.cache.hit` y log con `Correlation-ID`.

### E2E sugerido
- Crear orden → procesar pago → crear notificación.
- Consultar eventos por `orderId` y por `Correlation-ID` para validar trazabilidad.

## Debug y Observabilidad
- Actuator: `/actuator/health`, `/actuator/metrics`, `/actuator/prometheus`.
- Correlation-ID en headers: `X-Correlation-ID`.
- Logs JSON y búsqueda por correlación.

### Métricas recomendadas
- Tasa de éxito/latencia por endpoint.
- Tamaño de cola Outbox, tasa procesada y latencia.

## Estándares y Calidad
- Seguir guías en `docs/estandares-y-convenciones.md`.
- Aplicar checklist de review `docs/checklist-code-review.md`.