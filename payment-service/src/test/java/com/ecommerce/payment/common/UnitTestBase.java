package com.ecommerce.payment.common;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Base class for all unit tests in the Payment Service.
 * 
 * Provides common setup and teardown functionality for unit tests,
 * including Mockito initialization and cleanup.
 * 
 * Features:
 * - Mockito extension for automatic mock injection
 * - Per-class test instance lifecycle for better performance
 * - Common setup and teardown methods
 * - Proper mock cleanup between tests
 */
@ExtendWith(MockitoExtension.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public abstract class UnitTestBase {
    
    private AutoCloseable mockitoCloseable;
    
    @BeforeEach
    void setUpUnitTest() {
        // Initialize Mockito annotations
        mockitoCloseable = MockitoAnnotations.openMocks(this);
        
        // Call template method for subclass setup
        setUpTest();
    }
    
    @AfterEach
    void tearDownUnitTest() throws Exception {
        // Call template method for subclass cleanup
        tearDownTest();
        
        // Close Mockito resources
        if (mockitoCloseable != null) {
            mockitoCloseable.close();
        }
    }
    
    /**
     * Template method for subclasses to perform additional setup.
     * Override this method to add custom setup logic.
     */
    protected void setUpTest() {
        // Default implementation does nothing
    }
    
    /**
     * Template method for subclasses to perform additional cleanup.
     * Override this method to add custom cleanup logic.
     */
    protected void tearDownTest() {
        // Default implementation does nothing
    }
}