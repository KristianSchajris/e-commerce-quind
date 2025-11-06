# Estándares de Código y Convenciones

## Estructura y Paquetes
- Hexagonal/Clean Architecture: `domain`, `application`, `infrastructure`, `web`.
- Nomenclatura clara y consistente; sin abreviaturas crípticas.

## Nombres y Commit Messages
- Nombres descriptivos en clases/métodos; evitar una sola letra.
- `Conventional Commits`: `feat`, `fix`, `refactor`, `docs`, `test`, `chore`.
- Branches: `feature/*`, `fix/*`, `chore/*`.

## Estilo y Calidad
- Formato consistente (Google Java Style o configuración del proyecto).
- Null-safety: preferir Optional/validaciones; evitar `null` como flujo normal.
- DTOs y mapeos explícitos; no exponer entidades de dominio al exterior.

## Errores y Excepciones
- Excepciones específicas de dominio; manejo reactivo (`onErrorResume`/`onErrorMap`).
- No capturar excepciones genéricas sin re-lanzar o loguear apropiadamente.

## Logging y Métricas
- Log JSON estructurado; incluir `Correlation-ID` y campos de negocio.
- Métricas con `Micrometer`: nombres `service.metric` y tags consistentes.
- Endpoints Actuator habilitados y seguros.

## Kafka y Eventos
- Tópicos por agregado; claves estables; contratos versionados.
- Consumidores idempotentes; retries/backoff con límites.

## Bases de Datos
- PostgreSQL con R2DBC; consultas reactivas y uso de índices.
- MongoDB para event store; snapshots para agregados grandes.
- Redis compartido con namespaces/DB index por servicio; TTLs explícitos.

## Configuración y Secretos
- Externalizar variables; evitar credenciales en código.
- `.env`, `ConfigMap`, `Secret` y perfiles Spring (`docker`, `prod`, etc.).

## API y Documentación
- Versionado de API (`/v1`, `/v2`); compatibilidad hacia atrás cuando aplique.
- OpenAPI actualizado por cambio de contrato; Postman sincronizado.
- ADRs para decisiones relevantes y trade-offs.