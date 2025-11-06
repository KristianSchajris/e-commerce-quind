# Definición de SLIs y SLOs para Métricas de Negocio

## Alcance y metodología
- Ventana de medición: 30 días móviles; granularidad: 1 minuto.
- SLIs: latencias P95/P99, tasas de éxito, disponibilidad, lag de colas.
- SLOs: objetivos por servicio y end-to-end; error budget mensual: 1%.

## Order Service
- SLI: Latencia P95 de `POST /orders` hasta persistencia de `OrderCreated`.
- SLI: Tasa de éxito de creación de órdenes.
- SLO: P95 ≤ 300 ms; éxito ≥ 99.0%; disponibilidad ≥ 99.0%.
- Medición: timestamps en gateway y event store (Mongo); métricas Actuator.
- Alertas:
  - `order_creation_p95 > 300ms` 3 veces en 10 minutos.
  - `order_creation_success_rate < 99%` por 15 minutos.

## Payment Service
- SLI: Tasa de `PaymentProcessed` vs `PaymentInitiated`.
- SLI: Latencia P95 del ciclo de pago.
- SLO: éxito ≥ 98.0%; P95 ≤ 2 s; disponibilidad ≥ 99.0%.
- Medición: contadores de eventos en Kafka; estado persistido (Postgres/R2DBC).
- Alertas:
  - `payment_success_rate < 98%` por 15 minutos.
  - `payment_p95 > 2s` por 10 minutos.

## Notification Service
- SLI: Tasa de entrega exitosa por canal (email/SMS).
- SLI: Latencia P95 de envío por canal.
- SLO: éxito ≥ 99.0%; P95 ≤ 1 s; disponibilidad ≥ 99.0%.
- Medición: confirmaciones de proveedores y estados internos; claves Redis de idempotencia.
- Alertas:
  - `notification_success_rate < 99%` por 15 minutos.
  - `notification_p95 > 1s` por 10 minutos.

## End-to-End (E2E)
- SLI: Tiempo de ciclo P95 (creación de orden → pago → notificación).
- SLO: P95 ≤ 60 s; éxito ≥ 97.0%.
- Medición: trazas con `correlation-id` y agregación de tiempos.
- Alertas:
  - `e2e_cycle_p95 > 60s` por 10 minutos.

## Confiabilidad de plataforma
- SLI: Lag de Kafka P95 ≤ 500 ms.
- SLI: Tasa de errores de Redis ≤ 0.1%.
- SLI: Disponibilidad Mongo/Postgres ≥ 99.5%.
- Alertas:
  - `lag_kafka_p95 > 500ms` por 5 minutos.
  - `redis_error_rate > 0.1%` por 10 minutos.

## Instrumentación y recolección
- Exponer métricas con Spring Actuator (`/actuator/metrics`) y contadores de eventos.
- Recolección: Prometheus; visualización: Grafana.
- Trazabilidad: `correlation-id` (ADR-006) para medir E2E.

## Error Budget y Burn Rate
- Error budget mensual: 1% (equivale a ~7.2 horas de indisponibilidad).
- Alertas de burn rate (multi-ventana):
  - Alta severidad: 2% en 1h y 1% en 6h.
  - Media severidad: 0.5% en 24h y 0.25% en 72h.
- Objetivo: detectar consumos acelerados del presupuesto y activar mitigaciones.

## Formulación y ejemplos (PromQL)
- Latencia P95 (histograma): `histogram_quantile(0.95, sum(rate(http_server_requests_seconds_bucket[5m])) by (le, route))`
- Tasa de éxito: `sum(rate(http_server_requests_seconds_count{status=~"2..|3.."}[5m])) / sum(rate(http_server_requests_seconds_count[5m]))`
- Disponibilidad: `1 - (sum(rate(http_server_requests_seconds_count{status=~"5..|0"}[5m])) / sum(rate(http_server_requests_seconds_count[5m])))`
- Lag de Kafka por consumer group: `sum(kafka_consumergroup_group_lag) by (topic,group)` o métrica equivalente del exporter.
- Redis error rate: `sum(rate(redis_commands_errors_total[5m])) / sum(rate(redis_commands_total[5m]))`

## Métricas de negocio adicionales
- Conversión Orden→Pago: `payment_success_total / order_created_total` (por ventana).
- Éxito de notificación por canal: `notification_success_total{channel=~"email|sms"} / notification_attempt_total{channel=~"email|sms"}`.
- Reintentos por causa: contar eventos `NotificationRetried` y `PaymentRetried` por tipo de fallo.

## Tablero sugerido (Grafana)
- Panel Order: latencia P95, tasa de éxito, disponibilidad.
- Panel Payment: éxito y latencia P95, errores por proveedor.
- Panel Notification: éxito por canal, latencia, reintentos.
- Panel Plataforma: lag Kafka, Redis error rate, DB disponibilidad.

## Ejemplos de métricas/consultas
- `order_creation_duration_seconds{quantile="0.95"}`
- `payment_success_total / payment_initiated_total`
- `notification_success_total{channel="email"}`
- `kafka_consumer_lag_p95`
- `redis_commands_error_total / redis_commands_total`
 - `availability_ratio{service="order-service"}`
 - `burn_rate_1h` vs `burn_rate_6h` (alerta multi-ventana)