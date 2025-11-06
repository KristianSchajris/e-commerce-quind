Texto revisado con visión de mejora continua, mitigaciones prácticas y arquitectura distribuida fundamentada.
# ADR-009: Event Sourcing Strategy

## Estado
Aceptado (aplicado selectivamente)

## Contexto
El sistema maneja procesos donde es valioso reconstruir el estado a partir de eventos (órdenes, pagos), auditar cambios y permitir rehidratación. Sin embargo, event sourcing introduce complejidad y no se justifica en todos los agregados.

## Decisión
Aplicar **event sourcing de forma selectiva** en agregados críticos (`Order`, `Payment`), publicando eventos de dominio en Kafka y utilizando proyecciones para consultas. El resto de agregados usan persistencia tradicional. Se implementa **Outbox Pattern** para garantizar entrega confiable de eventos.

## Consecuencias
Positivas:
- Auditoría completa y reconstrucción de estado donde importa.
- Resiliencia y mejores capacidades de integración.
- Separación clara entre escritura (eventos) y lectura (proyecciones).

Negativas:
- Mayor complejidad de implementación y pruebas.
- Necesidad de herramientas para migraciones y versionado de eventos.

## Alternativas Consideradas
1. Event sourcing en todo el sistema: Rechazado por complejidad innecesaria.
2. Solo persistencia tradicional: Rechazado; limita auditoría y rehidratación en dominios críticos.
3. CDC sin eventos de dominio explícitos: Rechazado por menor claridad semántica.