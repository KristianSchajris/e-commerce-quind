package com.ecommerce.notification.infrastructure.persistence.mapper.base;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Base Entity Mapper Abstract Class
 * 
 * Provides common functionality for all entity mappers including:
 * - Null validation and safe handling
 * - Collection conversion utilities
 * - Logging for debugging conversions
 * - Common validation methods
 * - Error handling patterns
 * 
 * Infrastructure Layer:
 * - Common mapping functionality
 * - Standardized conversion patterns
 * - Cross-cutting mapping concerns
 * 
 * @param <D> Domain object type
 * @param <E> Entity type
 */
public abstract class BaseEntityMapper<D, E> implements EntityMapper<D, E> {
    
    protected final Logger logger = LoggerFactory.getLogger(getClass());
    
    @Override
    public final D toDomain(E entity) {
        if (entity == null) {
            logger.debug("Converting null entity to domain object - returning null");
            return null;
        }
        
        try {
            logger.debug("Converting entity to domain: {}", getEntityIdentifier(entity));
            
            // Validate entity before conversion
            validateEntity(entity);
            
            // Perform the actual conversion
            D domain = doToDomain(entity);
            
            // Validate domain after conversion
            if (domain != null) {
                validateDomain(domain);
                logger.debug("Successfully converted entity to domain: {}", getDomainIdentifier(domain));
            }
            
            return domain;
            
        } catch (Exception e) {
            logger.error("Failed to convert entity to domain: {}", getEntityIdentifier(entity), e);
            throw new EntityMappingException(
                "Failed to convert entity to domain: " + e.getMessage(),
                e,
                getEntityClass(),
                getDomainClass()
            );
        }
    }
    
    @Override
    public final E toEntity(D domain) {
        if (domain == null) {
            logger.debug("Converting null domain object to entity - returning null");
            return null;
        }
        
        try {
            logger.debug("Converting domain to entity: {}", getDomainIdentifier(domain));
            
            // Validate domain before conversion
            validateDomain(domain);
            
            // Perform the actual conversion
            E entity = doToEntity(domain);
            
            // Validate entity after conversion
            if (entity != null) {
                validateEntity(entity);
                logger.debug("Successfully converted domain to entity: {}", getEntityIdentifier(entity));
            }
            
            return entity;
            
        } catch (Exception e) {
            logger.error("Failed to convert domain to entity: {}", getDomainIdentifier(domain), e);
            throw new EntityMappingException(
                "Failed to convert domain to entity: " + e.getMessage(),
                e,
                getDomainClass(),
                getEntityClass()
            );
        }
    }
    
    @Override
    public final List<D> toDomainList(List<E> entities) {
        if (entities == null) {
            logger.debug("Converting null entity list to domain list - returning empty list");
            return Collections.emptyList();
        }
        
        if (entities.isEmpty()) {
            logger.debug("Converting empty entity list to domain list - returning empty list");
            return Collections.emptyList();
        }
        
        logger.debug("Converting {} entities to domain objects", entities.size());
        
        try {
            List<D> domains = entities.stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
            
            logger.debug("Successfully converted {} entities to {} domain objects", 
                entities.size(), domains.size());
            
            return domains;
            
        } catch (Exception e) {
            logger.error("Failed to convert entity list to domain list", e);
            throw new EntityMappingException(
                "Failed to convert entity list to domain list: " + e.getMessage(),
                e,
                getEntityClass(),
                getDomainClass()
            );
        }
    }
    
    @Override
    public final List<E> toEntityList(List<D> domains) {
        if (domains == null) {
            logger.debug("Converting null domain list to entity list - returning empty list");
            return Collections.emptyList();
        }
        
        if (domains.isEmpty()) {
            logger.debug("Converting empty domain list to entity list - returning empty list");
            return Collections.emptyList();
        }
        
        logger.debug("Converting {} domain objects to entities", domains.size());
        
        try {
            List<E> entities = domains.stream()
                .map(this::toEntity)
                .collect(Collectors.toList());
            
            logger.debug("Successfully converted {} domain objects to {} entities", 
                domains.size(), entities.size());
            
            return entities;
            
        } catch (Exception e) {
            logger.error("Failed to convert domain list to entity list", e);
            throw new EntityMappingException(
                "Failed to convert domain list to entity list: " + e.getMessage(),
                e,
                getDomainClass(),
                getEntityClass()
            );
        }
    }
    
    /**
     * Validate entity before/after conversion
     * 
     * @param entity entity to validate
     * @throws EntityMappingException if validation fails
     */
    protected void validateEntity(E entity) {
        if (entity == null) {
            throw new EntityMappingException("Entity cannot be null");
        }
        
        // Delegate to specific validation
        doValidateEntity(entity);
    }
    
    /**
     * Validate domain object before/after conversion
     * 
     * @param domain domain object to validate
     * @throws EntityMappingException if validation fails
     */
    protected void validateDomain(D domain) {
        if (domain == null) {
            throw new EntityMappingException("Domain object cannot be null");
        }
        
        // Delegate to specific validation
        doValidateDomain(domain);
    }
    
    /**
     * Get entity identifier for logging
     * 
     * @param entity the entity
     * @return entity identifier string
     */
    protected String getEntityIdentifier(E entity) {
        if (entity == null) {
            return "null";
        }
        return entity.getClass().getSimpleName() + "@" + System.identityHashCode(entity);
    }
    
    /**
     * Get domain identifier for logging
     * 
     * @param domain the domain object
     * @return domain identifier string
     */
    protected String getDomainIdentifier(D domain) {
        if (domain == null) {
            return "null";
        }
        return domain.getClass().getSimpleName() + "@" + System.identityHashCode(domain);
    }
    
    /**
     * Get entity class for error reporting
     * 
     * @return entity class
     */
    protected abstract Class<E> getEntityClass();
    
    /**
     * Get domain class for error reporting
     * 
     * @return domain class
     */
    protected abstract Class<D> getDomainClass();
    
    /**
     * Perform entity-specific validation
     * 
     * @param entity entity to validate
     * @throws EntityMappingException if validation fails
     */
    protected abstract void doValidateEntity(E entity);
    
    /**
     * Perform domain-specific validation
     * 
     * @param domain domain object to validate
     * @throws EntityMappingException if validation fails
     */
    protected abstract void doValidateDomain(D domain);
    
    /**
     * Perform the actual entity to domain conversion
     * 
     * @param entity entity to convert
     * @return domain object
     */
    protected abstract D doToDomain(E entity);
    
    /**
     * Perform the actual domain to entity conversion
     * 
     * @param domain domain object to convert
     * @return entity
     */
    protected abstract E doToEntity(D domain);
}