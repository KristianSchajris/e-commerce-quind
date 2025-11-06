# Runbook de Respuesta a Incidentes

## Objetivo
- Restablecer operación segura y rápida ante fallos, minimizando impacto en negocio y usuarios.

## Alcance y servicios
- Plataformas: `api-gateway`, `order-service`, `payment-service`, `notification-service`.
- Infraestructura: Kafka, Redis, MongoDB (Event Store), PostgreSQL (R2DBC).

## Roles y responsabilidades
- On-call: coordina triage y mitigación, mantiene comunicación.
- Owners de servicio: responsables de su servicio y dependencias.
- Comunicación: informa progreso en canal de incidentes y stakeholders.

## Severidades
- SEV-1: caída total, pérdida de datos, impacto crítico.
- SEV-2: degradación notable (errores 5xx, latencia alta, timeouts).
- SEV-3: fallos acotados, funcionalidades no críticas.
- SEV-4: informativo (mantenimiento programado, warnings).

## Detección y alertas
- Salud: `GET /actuator/health` por servicio.
- Métricas: `GET /actuator/metrics` por servicio.
- Logs: `docker-compose logs -f <service>`.
- Estado contenedores: `docker-compose ps`.
- Brokers/DB:
  - Kafka: `docker-compose logs -f kafka`
  - Redis: `redis-cli -h localhost -p 6379 ping`
  - Mongo: `mongosh --eval "db.serverStatus()"`
  - Postgres: `psql -h localhost -U postgres -c "\l"`

## Triage inicial (≤10 minutos)
1) Validar contenedores: `docker-compose ps`.
2) Gateway: `curl -s http://localhost:8080/actuator/health`.
3) Servicios:
   - `order-service`: `curl -s http://localhost:8081/actuator/health`
   - `payment-service`: `curl -s http://localhost:8082/actuator/health`
   - `notification-service`: `curl -s http://localhost:8083/actuator/health`
4) Infra: Kafka, Redis, Mongo, Postgres (comandos arriba).
5) Identificar síntoma principal (caída, errores, latencia, inconsistencia) y severidad.

## Acciones de mitigación por escenario
### Kafka caído o lag alto
- Reiniciar broker: `docker-compose restart kafka`.
- Reducir throughput de productores temporalmente.
- Validar reintentos y DLQ si aplica.

### Redis indisponible o latencia alta
- Confirmar degradación graciosa en `OrderCacheService`.
- Invalidar claves problemáticas: `redis-cli keys "orders:*" | xargs redis-cli del`.
- Deshabilitar temporalmente cache en pagos si es fuente de errores.

### MongoDB (Event Store) indisponible
- Reiniciar contenedor: `docker-compose restart mongo`.
- Priorizar operaciones core (creación/actualización) y posponer consultas de auditoría.

### Postgres/R2DBC errores de conexión (especialmente `payment-service`)
- Revisar credenciales/env: `docker-compose config | grep POSTGRES`.
- Ejecutar/validar migraciones iniciales: `scripts/sql/init-payment-db.sql`.
- Reiniciar servicio tras restaurar DB: `docker-compose restart payment-service`.

### API Gateway rutas incorrectas o errores
- Ver rutas/estado: `curl -s http://localhost:8080/actuator/health`.
- Probar endpoints: `curl -i http://localhost:8080/orders` y similares.
- Revisar configuración y logs del gateway.

### Fallos externos (proveedor de pago / SMTP / SMS)
- Revisar timeouts y reintentos en `PaymentProcessor` y `NotificationService`.
- Ver compensaciones de saga: eventos de fallo y estados de orden.

## Escenarios adicionales de datos y eventos
### Backlog o atasco en Outbox (Entrega Confiable)
- Verificar tamaño de tabla/cola Outbox: `SELECT count(*) FROM outbox WHERE processed = false;` (Postgres).
- Confirmar estado del procesador: logs del `OutboxProcessor` y métricas de publicación.
- Mitigaciones:
  - Aumentar paralelo del procesador (config de workers/batch size) temporalmente.
  - Reintentar lote fallido: marcar mensajes como `retryable` y relanzar.
  - Si hay eventos huérfanos, rehidratar desde estado fuente y reconstruir.

### Mensajes en DLQ (Kafka)
- Identificar causa raíz: esquema incompatible, tiempo de procesamiento, excepción de negocio.
- Procedimiento de reproceso:
  - Validar y corregir payloads (schema evolution si aplica).
  - Reprocesar desde DLQ hacia tópico principal con un `replayer` controlado.
  - Monitorear `consumer lag` y tasa de éxito durante el reproceso.

### Estados inconsistentes en Saga
- Detectar órdenes con estados intermedios prolongados (`PENDING_PAYMENT`, `FAILED_NOTIFICATION`).
- Acciones:
  - Ejecutar compensaciones explicitas (cancelación/reverso) según política.
  - Disparar evento de corrección o comando manual vía API si está documentado.
  - Registrar en postmortem las rutas de recuperación.

## Operación en Kubernetes (alternativa a Docker Compose)
- Salud y estado:
  - `kubectl get pods -n ecommerce`
  - `kubectl describe pod <pod> -n ecommerce`
  - `kubectl logs -n ecommerce <pod> -f`
- Reinicios y despliegues:
  - `kubectl rollout restart deployment/<svc> -n ecommerce`
  - `kubectl rollout status deployment/<svc> -n ecommerce`
- Acceso y diagnóstico:
  - `kubectl port-forward -n ecommerce svc/<svc> 8081:8081`
  - `kubectl top pod -n ecommerce`
- Brokers/DB en K8s:
  - Kafka: observar operadores o charts; revisar `kafka-consumer-lag`.
  - Redis/Mongo/Postgres: readiness/liveness, PVCs y IOPS.

## Procedimientos de reintento y rehidratación
- Reintento controlado: habilitar retries con backoff exponencial y límites.
- Rehidratación de agregados: reconstrucción desde Event Store cuando existan huecos.
- Auditoría post-proceso: comparar contadores de `produced` vs `consumed` y estados finales.

## Comunicación durante el incidente
- Abrir canal `#incidentes` con resumen: impacto, alcance, ETA, acciones.
- Actualizar cada 15 minutos para SEV-1/SEV-2, cada 30 para SEV-3.
- Documentar decisiones y cambios aplicados.

## Rollback y restauración
- Rollback de configuración: restaurar `.env` estable y reiniciar servicios.
- Validar integridad post-restauración: estados de órdenes y pagos consistentes.

## Cierre y Postmortem (24–72h)
- Línea de tiempo, causa raíz, impacto, acciones correctivas/preventivas.
- Referenciar diagramas `docs/architecture/c4-*` y ADRs relevantes.
- Crear tareas de mejora y asignarlas.

## Referencias rápidas
- `docker-compose up -d` / `docker-compose restart <service>`
- Kafka topics: centralizar nombres y revisar lag.
- Redis namespaces: `orders:*`, `payments:*`, `notifications:*`.
- Event Store REST: controllers para auditoría.