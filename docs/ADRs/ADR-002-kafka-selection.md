# ADR-002: Kafka Selection

## Estado
Aceptado

## Contexto
El sistema requiere un broker de mensajes confiable y escalable para comunicación entre microservicios y procesamiento de eventos. Se necesita soportar alto volumen, persistencia, orden de mensajes y tolerancia a fallos.

## Decisión
Adoptar **Apache Kafka** como broker principal para comunicación entre servicios, con configuración basada en particiones por agregado, factor de replicación 3 y uso de librerías Spring Kafka y Reactor Kafka.

## Consecuencias
Positivas:
- Alto rendimiento y escalabilidad.
- Soporte nativo para event sourcing.
- Durabilidad y orden garantizado por partición.
- Ecosistema maduro y soporte comunitario.

Negativas:
- Complejidad operativa y curva de aprendizaje.
- Requiere mantenimiento de clúster y recursos adicionales.
- Consistencia eventual en algunos escenarios.

## Alternativas Consideradas
1. RabbitMQ: Rechazada por limitaciones de throughput.
2. Amazon SQS/SNS: Rechazada por vendor lock-in.
3. Apache Pulsar: Rechazada por menor madurez.
4. Redis Pub/Sub: Rechazada por falta de persistencia.