# ADR-006: MySQL Database Selection

## Estado 
Rechazado

## Contexto 
El sistema requiere una base de datos relacional para transacciones con integridad referencial, consultas complejas y capacidades como manejo de JSON, CTEs, funciones ventana e indexación avanzada. Se evaluó **MySQL+** frente a **PostgreSQL** como motor principal para `order-service` y `payment-service`, considerando rendimiento, conjunto de características, madurez del ecosistema, costos operativos y compatibilidad con el stack actual.

## Decisión 
Rechazar **MySQL** como base de datos relacional primaria en este momento y mantener **PostgreSQL** como elección principal. Esta decisión se fundamenta en la alineación de PostgreSQL con nuestros patrones de consulta (especialmente sobre `JSONB`), la flexibilidad de indexación (GIN/GiST), y la coherencia con la infraestructura y tooling existente.

## Consecuencias 
Positivas: 
- Coherencia con los manifiestos y prácticas operativas actuales (PostgreSQL ya provisionado y monitoreado).
- Mejor alineación con consultas y operadores ricos sobre JSON (`JSONB`) y estrategias de indexación avanzadas.
- Evita costos de migración y ajustes de dialecto en repositorios, migraciones y observabilidad.

Negativas: 
- Menor alineación si se requiere compatibilidad estricta con herramientas que dependen de MySQL.
- Se pospone el aprovechamiento de opciones nativas de replicación/HA de MySQL (Group Replication, InnoDB Cluster).
- Equipos con mayor experiencia previa en MySQL podrían enfrentar diferencias de sintaxis/semántica al trabajar con PostgreSQL.

## Alternativas Consideradas 
1. Adoptar MySQL como motor principal: Rechazada porque las operaciones y operadores sobre `JSONB`, la flexibilidad de indexación (GIN/GiST) y nuestras consultas actuales se benefician más de PostgreSQL; además se introduciría un costo de migración significativo en infraestructura y código.
2. Usar únicamente MongoDB: Rechazada porque se requieren garantías relacionales (transacciones, joins complejos, constraints) que no se satisfacen plenamente con un motor documental.