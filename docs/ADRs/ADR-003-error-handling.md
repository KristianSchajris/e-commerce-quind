# ADR-003: Error Handling

## Estado
Aceptado

## Contexto
El sistema distribuido requiere manejo de errores y consistencia entre microservicios para coordinar transacciones complejas, manejar fallos parciales y mantener trazabilidad.

## Decisión
Implementar un enfoque basado en el **Patrón Saga**, manejo de errores reactivo, uso de **circuit breakers**, excepciones específicas de dominio y propagación de Correlation ID para trazabilidad.

## Consecuencias
Positivas:
- Resiliencia ante fallos distribuidos.
- Consistencia eventual mediante compensaciones.
- Mejor trazabilidad y observabilidad.
- Experiencia de usuario más estable.

Negativas:
- Aumento de complejidad.
- Requiere lógica adicional de compensación.
- Dificultad en pruebas de escenarios de fallo.

## Alternativas Consideradas
1. Two-Phase Commit (2PC): Rechazado por no escalar en microservicios.
2. Event Sourcing único: Rechazado por insuficiente para compensación.
3. Transacciones distribuidas: Rechazadas por acoplamiento.