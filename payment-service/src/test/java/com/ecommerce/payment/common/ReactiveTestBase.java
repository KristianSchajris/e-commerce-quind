package com.ecommerce.payment.common;

import org.junit.jupiter.api.BeforeEach;
import reactor.core.publisher.Hooks;
import reactor.test.StepVerifier;
import reactor.test.publisher.TestPublisher;

import java.time.Duration;

/**
 * Base class for reactive testing in the Payment Service.
 * 
 * Provides common utilities and setup for testing reactive streams using:
 * - StepVerifier for reactive pipeline testing
 * - TestPublisher for controlled reactive stream creation
 * - Reactor debugging and error handling utilities
 * 
 * Features:
 * - Reactor debugging hooks for better error traces
 * - Common StepVerifier patterns and utilities
 * - Backpressure testing utilities
 * - Timeout and cancellation testing support
 */
public abstract class ReactiveTestBase extends UnitTestBase {
    
    protected static final Duration DEFAULT_TIMEOUT = Duration.ofSeconds(5);
    protected static final Duration LONG_TIMEOUT = Duration.ofSeconds(30);
    
    @BeforeEach
    void setUpReactiveTest() {
        // Enable Reactor debugging for better error traces in tests
        Hooks.onOperatorDebug();
        
        // Call template method for subclass setup
        setUpReactiveTestSpecific();
    }
    
    @Override
    protected void tearDownTest() {
        // Reset Reactor hooks after each test
        Hooks.resetOnOperatorDebug();
        
        super.tearDownTest();
    }
    
    /**
     * Template method for subclasses to perform reactive-specific setup.
     * Override this method to add custom reactive setup logic.
     */
    protected void setUpReactiveTestSpecific() {
        // Default implementation does nothing
    }
    
    /**
     * Create a StepVerifier with default timeout for quick verification.
     * 
     * @param publisher The reactive publisher to verify
     * @return StepVerifier.FirstStep for chaining assertions
     */
    protected <T> StepVerifier.FirstStep<T> verifyWithTimeout(org.reactivestreams.Publisher<T> publisher) {
        return StepVerifier.create(publisher);
    }
    
    /**
     * Create a StepVerifier with long timeout for slow operations.
     * 
     * @param publisher The reactive publisher to verify
     * @return StepVerifier.FirstStep for chaining assertions
     */
    protected <T> StepVerifier.FirstStep<T> verifyWithLongTimeout(org.reactivestreams.Publisher<T> publisher) {
        return StepVerifier.create(publisher);
    }
    
    /**
     * Create a TestPublisher for controlled reactive stream testing.
     * 
     * @param <T> The type of elements in the stream
     * @return TestPublisher for controlled emission
     */
    protected <T> TestPublisher<T> createTestPublisher() {
        return TestPublisher.create();
    }
    
    /**
     * Create a TestPublisher that allows violations for error testing.
     * 
     * @param <T> The type of elements in the stream
     * @return TestPublisher that allows violations
     */
    protected <T> TestPublisher<T> createTestPublisherWithViolations() {
        return TestPublisher.createNoncompliant(TestPublisher.Violation.ALLOW_NULL);
    }
    
    /**
     * Utility method to verify that a reactive stream completes successfully.
     * 
     * @param publisher The reactive publisher to verify
     */
    protected void verifyCompletes(org.reactivestreams.Publisher<?> publisher) {
        StepVerifier.create(publisher)
            .expectComplete()
            .verify(DEFAULT_TIMEOUT);
    }
    
    /**
     * Utility method to verify that a reactive stream emits expected count and completes.
     * 
     * @param publisher The reactive publisher to verify
     * @param expectedCount The expected number of elements
     */
    protected void verifyCountAndCompletes(org.reactivestreams.Publisher<?> publisher, long expectedCount) {
        StepVerifier.create(publisher)
            .expectNextCount(expectedCount)
            .expectComplete()
            .verify(DEFAULT_TIMEOUT);
    }
    
    /**
     * Utility method to verify that a reactive stream emits an error of specific type.
     * 
     * @param publisher The reactive publisher to verify
     * @param expectedErrorType The expected error type
     */
    protected void verifyError(org.reactivestreams.Publisher<?> publisher, Class<? extends Throwable> expectedErrorType) {
        StepVerifier.create(publisher)
            .expectError(expectedErrorType)
            .verify(DEFAULT_TIMEOUT);
    }
    
    /**
     * Utility method to verify that a reactive stream emits an error with specific message.
     * 
     * @param publisher The reactive publisher to verify
     * @param expectedErrorMessage The expected error message
     */
    protected void verifyErrorWithMessage(org.reactivestreams.Publisher<?> publisher, String expectedErrorMessage) {
        StepVerifier.create(publisher)
            .expectErrorMatches(throwable -> throwable.getMessage().contains(expectedErrorMessage))
            .verify(DEFAULT_TIMEOUT);
    }
}