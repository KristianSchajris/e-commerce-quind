# ADR-005: RabbitMQ Message Broker

## Estado
Rechazado (con opción para casos puntuales)

## Contexto
Se evaluó el uso de RabbitMQ como broker de mensajes para comunicación entre microservicios, especialmente por sus patrones de routing (topic/direct), facilidad de uso y soporte extendido. Sin embargo, el sistema prioriza alto throughput, persistencia duradera y orden por partición, requisitos más alineados con Apache Kafka.

## Decisión
Mantener **Apache Kafka** como broker principal del sistema. RabbitMQ no se adopta actualmente; podría considerarse para integraciones puntuales que requieran patrones avanzados de routing o colas de trabajo de baja latencia sin requisitos fuertes de persistencia/rehidratación.

## Consecuencias
Positivas:
- Uniformidad tecnológica alrededor de Kafka y su ecosistema.
- Aprovechamiento de event sourcing y persistencia por partición.
- Menor complejidad operativa al evitar doble stack de mensajería.

Negativas:
- Menor flexibilidad en patrones de routing nativos (respecto a RabbitMQ).
- Posible sobrecarga para casos simples que una cola tradicional resolvería rápidamente.

## Alternativas Consideradas
1. Adoptar RabbitMQ como broker primario: Rechazado por no cumplir mejor los requisitos de persistencia y event sourcing.
2. Doble broker (Kafka + RabbitMQ): Rechazado por complejidad operativa y costo de mantenimiento.
3. Servicios administrados en cloud (ej. SQS/SNS): Rechazado por riesgo de vendor lock-in y requisitos on-prem.