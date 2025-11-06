Documento mejorado que justifica la adopción de un patrón híbrido asíncrono/síncrono con claridad técnica.
# ADR-007: Synchronous REST Communication

## Estado
Aceptado (patrón híbrido)

## Contexto
La plataforma combina flujos que requieren respuesta inmediata (consultas, confirmaciones de pago, disponibilidad) con procesos asíncronos orientados a eventos (validaciones, notificaciones, actualizaciones de estado). Se necesita equilibrio entre latencia, consistencia y desac acoplamiento.

## Decisión
Adoptar un **patrón híbrido**: utilizar **REST síncrono** para operaciones de consulta y comandos que requieran respuesta rápida o confirmación inmediata; y **eventos asíncronos en Kafka** para propagación de cambios de estado y comunicación desacoplada entre dominios.

## Consecuencias
Positivas:
- Experiencia de usuario ágil en operaciones críticas.
- Menor acoplamiento al usar eventos para notificar cambios.
- Trazabilidad mediante Correlation ID en ambos canales.

Negativas:
- Coordinación adicional para mantener consistencia entre llamados síncronos y eventos.
- Riesgo de duplicidad si no se define claramente cuál canal domina cada caso.

## Alternativas Consideradas
1. Solo asíncrono (events-only): Rechazado por UX y tiempos de respuesta.
2. Solo síncrono: Rechazado por acoplamiento y escalabilidad limitada.
3. gRPC: Pospuesto; añade complejidad y no es requisito actual.