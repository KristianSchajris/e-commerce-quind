# Guía de Troubleshooting de Problemas Comunes

## Objetivo
- Proveer pasos prácticos y comandos para diagnosticar y corregir rápidamente fallos frecuentes.

## Checklist general
- Salud servicios: `curl -s http://localhost:<port>/actuator/health`.
- Logs: `docker-compose logs -f <service>`.
- Dependencias: Kafka, Redis, Mongo, Postgres (ver comandos en Runbook).
- Latencia y errores: `/actuator/metrics`, lag Kafka, hit ratio Redis, slow queries Postgres.

## Problemas comunes y resolución

### 1) Errores 5xx en `POST /orders`
- Checks:
  - `order-service` salud y logs.
  - Publicación de `OrderCreated` en Kafka sin errores.
  - Redis: timeouts/latencia anormal.
  - Mongo Event Store: escritura de eventos.
- Fix:
  - Invalidar cache de órdenes: `redis-cli keys "orders:*" | xargs redis-cli del`.
  - Reducir throughput temporal, revisar dependencias externas (inventario/pagos).
  - Confirmar compensaciones de saga si hay fallos.

### 2) Pagos quedan pendientes o no se procesan
- Checks:
  - Logs `payment-service` (`PaymentProcessor`).
  - Conexión R2DBC a Postgres (credenciales/env, migraciones).
  - Eventos `PaymentProcessed`/`PaymentFailed` en Kafka.
- Fix:
  - Corregir configuración Postgres y aplicar `scripts/sql/init-payment-db.sql`.
  - Ajustar timeouts del proveedor externo.
  - Reprocesar eventos colgados con idempotencia.

### 3) Notificaciones no entregadas
- Checks:
  - Consumo de Kafka en `notification-service`.
  - Redis para deduplicación/estado de entrega.
  - Conectividad SMTP/SMS.
- Fix:
  - Revisar claves Redis de idempotencia y timeouts.
  - Validar API keys y reintentos.

### 4) Latencia elevada (P95/P99)
- Checks:
  - Throughput del `api-gateway` y rate limiting.
  - Lag Kafka, hit ratio Redis, slow queries Postgres.
  - Tamaño de payloads y número de llamadas.
- Fix:
  - Activar caching en lecturas, optimizar payloads.
  - Aumentar consumidores/particiones Kafka en tópicos críticos.
  - Indexar consultas frecuentes y revisar planes de ejecución.

### 5) Inconsistencias entre estado de orden y pago
- Checks:
  - `OrderProcessingSaga` y eventos compensatorios.
  - `PaymentProcessedEventHandler` actualiza estado correctamente.
  - Event Store en Mongo refleja secuencia completa.
- Fix:
  - Reaplicar compensaciones, asegurar idempotencia en handlers.
  - Reproducir eventos en orden cronológico.

### 6) Kafka: lag alto o consumo detenido
- Checks:
  - Lag por consumidor, errores en suscripciones.
  - Configuración de tópicos y particiones.
- Fix:
  - Reiniciar consumidores, aumentar particiones, revisar backoff.

### 7) Redis: timeouts o claves corruptas
- Checks:
  - `redis-cli ping`, latencia, tamaño de valores.
  - Namespaces: `orders:*`, `payments:*`, `notifications:*`.
- Fix:
  - Eliminar claves problemáticas, ajustar TTLs, revisar circuit breakers.

### 8) MongoDB: escrituras/lecturas fallan
- Checks:
  - Estado del servidor: `mongosh --eval "db.serverStatus()"`.
  - Índices para consultas de eventos.
- Fix:
  - Reiniciar servicio, reconstruir índices si es necesario.

### 9) Postgres/R2DBC: conexiones o transacciones fallan
- Checks:
  - Variables de entorno (host, puerto, usuario, DB).
  - `psql` acceso, migraciones ejecutadas.
- Fix:
  - Aplicar scripts `scripts/sql/*.sql`, revisar pool de conexiones.

## Herramientas y comandos útiles
- `docker-compose ps`, `docker-compose logs -f <service>`, `docker-compose restart <service>`.
- `curl` para endpoints de salud y APIs.
- `redis-cli`, `mongosh`, `psql` para dependencias.

## Matriz de decisión rápida
- ¿Es SEV-1? → Escalar, comunicar, priorizar restauración básica.
- ¿Afecta core (orden/pago)? → Mitigar y activar compensaciones.
- ¿Es dependencia externa? → Ajustar timeouts/reintentos, aislar impacto.