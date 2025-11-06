# ADR-010: Service Port Scheme

## Estado
Aceptado

## Contexto
Para operación local, despliegue en contenedores y entornos de integración, se requiere un esquema consistente de puertos por servicio que evite conflictos, facilite descubrimiento y estandarice configuraciones (docker-compose, Kubernetes y documentación).

## Decisión
Definir un esquema base de puertos para servicios principales:
- `api-gateway`: 8080
- `order-service`: 8081
- `payment-service`: 8082
- `notification-service`: 8083
- Dependencias (ejemplo): PostgreSQL y MongoDB usan sus puertos estándar internos; el mapeo externo se gestiona por entorno.

Se documenta el esquema en `docker-compose.yml` y manifiestos de Kubernetes, manteniendo la flexibilidad para override por variables de entorno.

## Consecuencias
Positivas:
- Menos conflictos y mayor predictibilidad en desarrollo.
- Facilita documentación, monitoreo y configuración de health checks.
- Mejor experiencia en pruebas automáticas y CI.

Negativas:
- Requiere coordinación al añadir nuevos servicios.
- Posibles ajustes en entornos con puertos reservados.

## Alternativas Consideradas
1. Puertos aleatorios por servicio: Rechazado por impredecibilidad y dificultad de soporte.
2. Un puerto compartido vía gateway exclusivo: Rechazado; complica depuración directa de servicios.
3. Asignación dinámica por entorno: Pospuesto; añade complejidad sin beneficio claro.