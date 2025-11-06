package com.ecommerce.notification.infrastructure.persistence.mapper.base;

import java.util.List;

/**
 * Entity Mapper Interface
 * 
 * Generic interface that defines the contract for mapping between domain objects and persistence entities.
 * Provides standardized conversion methods with type safety.
 * 
 * Infrastructure Layer:
 * - Entity mapping contract
 * - Type-safe conversions
 * - Standardized mapping pattern
 * 
 * @param <D> Domain object type
 * @param <E> Entity type
 */
public interface EntityMapper<D, E> {
    
    /**
     * Convert persistence entity to domain object
     * 
     * @param entity the persistence entity
     * @return domain object or null if entity is null
     */
    D toDomain(E entity);
    
    /**
     * Convert domain object to persistence entity
     * 
     * @param domain the domain object
     * @return persistence entity or null if domain is null
     */
    E toEntity(D domain);
    
    /**
     * Convert list of persistence entities to list of domain objects
     * 
     * @param entities list of persistence entities
     * @return list of domain objects
     */
    List<D> toDomainList(List<E> entities);
    
    /**
     * Convert list of domain objects to list of persistence entities
     * 
     * @param domains list of domain objects
     * @return list of persistence entities
     */
    List<E> toEntityList(List<D> domains);
}