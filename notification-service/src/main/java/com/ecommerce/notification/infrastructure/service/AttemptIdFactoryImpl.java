package com.ecommerce.notification.infrastructure.service;

import com.ecommerce.notification.domain.service.AttemptIdFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Attempt ID Factory Implementation
 * 
 * Infrastructure implementation of AttemptIdFactory using IdGeneratorService.
 * Provides unique Long-based attempt IDs through sequence generation.
 * 
 * Infrastructure Layer:
 * - Domain service implementation
 * - ID generation integration
 * - Sequence-based ID allocation
 */
@Service
public class AttemptIdFactoryImpl implements AttemptIdFactory {
    
    @Autowired
    private IdGeneratorService idGeneratorService;
    
    /**
     * Generates a new unique attempt ID using sequence-based ID generation
     * 
     * @return new Long attempt ID
     */
    @Override
    public Long generate() {
        return idGeneratorService.generateAttemptId();
    }
}