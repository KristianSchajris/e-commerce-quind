# ADR-004: State Machine Centralization

## Estado
Aceptado

## Contexto
La gestión del ciclo de vida de las órdenes en e-commerce implica múltiples estados (creada, validada, pagada, despachada, cancelada, etc.) y transiciones gobernadas por reglas de negocio. En un sistema distribuido con varios microservicios, la dispersión de reglas de transición puede generar inconsistencias, duplicación de lógica y dificultades de trazabilidad.

## Decisión
Centralizar el control de estados dentro del agregado de dominio `Order` del `order-service`, utilizando el value object `OrderStatus` como máquina de estados explícita y validando transiciones a través de métodos de dominio (`validateTransition`, `canTransitionTo`). Las transiciones se ejecutan mediante métodos del agregado (`confirm`, `markAsPaid`, `cancel`, `markAsFailed`, etc.) y generan eventos de dominio que se publican de forma confiable usando el patrón Outbox y el puerto `EventPublisher`. La coordinación inter-servicios (inventario, pagos) se realiza mediante una saga orquestada (`OrderProcessingSaga`) y handlers de eventos (`PaymentProcessedEventHandler`, `PaymentFailedEventHandler`).

## Consecuencias
Positivas:
- Consistencia de reglas de negocio en transiciones de estado.
- Trazabilidad clara de cambios de estado y sus disparadores.
- Facilidad para auditar y añadir nuevas transiciones.
- Reducción de duplicación de lógica en múltiples servicios.

Negativas:
- Punto focal que requiere alta calidad y pruebas en `order-service`.
- Riesgo de cuellos de botella si no se escalan adecuadamente las operaciones.
- Mayor disciplina para coordinar comandos/eventos entre servicios.

Neutral/Consideraciones:
- La generación de algunos eventos es explícita (ej. `OrderCreated`, `OrderConfirmed`, `OrderCancelled`, `OrderFailed`), mientras que otros pasos (`PAID`, `SHIPPED`, `DELIVERED`) pueden agregar eventos adicionales según se necesite.
- La transición a `PAYMENT_PROCESSING` está disponible en el agregado pero actualmente no se invoca en el flujo; la confirmación inicia pagos y los handlers marcan `PAID` o `FAILED` según eventos externos.

## Alternativas Consideradas
1. Máquina de estados distribuida (cada servicio maneja su parte): Rechazada por riesgo de inconsistencias y mayor complejidad de coordinación.
2. Reglas implícitas con validaciones ad hoc: Rechazada por baja trazabilidad y difícil mantenimiento.
3. Orquestación externa (workflow engine): Pospuesta; añade complejidad operativa sin necesidad actual.