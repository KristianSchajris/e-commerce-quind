Versión refinada que explica la decisión de evitar bases compartidas bajo principios de autonomía y escalabilidad.
# ADR-008: Shared Database Pattern

## Estado
Rechazado

## Contexto
En arquitectura de microservicios surge la tentación de compartir una única base de datos entre múltiples servicios para simplificar la operación. Esto suele generar alto acoplamiento, rompe límites de dominio y complica la evolución independiente de cada servicio.

## Decisión
Evitar bases de datos compartidas entre servicios. Cada microservicio mantiene su **propia base de datos** alineada a su **modelo de dominio**, con integración mediante **eventos** y/o **APIs**. Se admiten vistas materializadas o proyecciones locales para consultas compuestas.

## Consecuencias
Positivas:
- Autonomía y escalabilidad por servicio.
- Menor acoplamiento y mayor independencia de despliegue.
- Claridad de límites de dominio y responsabilidades.

Negativas:
- Complejidad en consultas transversales (requiere proyecciones/eventos).
- Mayor superficie operativa (múltiples bases administradas).

## Alternativas Consideradas
1. Base compartida única: Rechazada por acoplamiento y riesgo de efectos colaterales.
2. Esquemas compartidos con permisos por servicio: Rechazado; mantiene acoplamiento.
3. Data mesh/datavault: Pospuesto; exceso de complejidad para el alcance actual.