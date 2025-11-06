package com.ecommerce.payment.domain.valueobject;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Currency;
import java.util.Objects;

/**
 * Money Value Object
 * 
 * Immutable value object representing monetary amounts with currency.
 * Implements proper money arithmetic and validation.
 * 
 * Design Patterns Applied:
 * - Value Object Pattern: Immutable, equality based on value
 * - Factory Method: Static factory methods for creation
 * 
 * Business Rules:
 * - Amount cannot be negative
 * - Currency operations must use same currency
 * - Proper rounding for monetary calculations
 */
public record Money(BigDecimal amount, Currency currency) {
    
    // Constants for common currencies and zero value
    public static final Currency USD = Currency.getInstance("USD");
    public static final Currency EUR = Currency.getInstance("EUR");
    public static final Money ZERO_USD = new Money(BigDecimal.ZERO, USD);
    public static final Money ZERO_EUR = new Money(BigDecimal.ZERO, EUR);
    
    /**
     * Constructor with validation
     * Ensures Money cannot be created with invalid values
     */
    public Money {
        Objects.requireNonNull(amount, "Amount cannot be null");
        Objects.requireNonNull(currency, "Currency cannot be null");
        
        if (amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Amount cannot be negative: " + amount);
        }
        
        // Ensure proper scale for monetary amounts
        amount = amount.setScale(currency.getDefaultFractionDigits(), RoundingMode.HALF_UP);
    }
    
    /**
     * Factory method to create Money from double amount
     * 
     * @param amount monetary amount
     * @param currency currency
     * @return Money instance
     */
    public static Money of(double amount, Currency currency) {
        return new Money(BigDecimal.valueOf(amount), currency);
    }
    
    /**
     * Factory method to create Money from BigDecimal amount
     * 
     * @param amount monetary amount
     * @param currency currency
     * @return Money instance
     */
    public static Money of(BigDecimal amount, Currency currency) {
        return new Money(amount, currency);
    }
    
    /**
     * Factory method to create USD Money
     * 
     * @param amount monetary amount
     * @return Money instance in USD
     */
    public static Money usd(double amount) {
        return of(amount, USD);
    }
    
    /**
     * Factory method to create USD Money from BigDecimal
     * 
     * @param amount monetary amount
     * @return Money instance in USD
     */
    public static Money usd(BigDecimal amount) {
        return of(amount, USD);
    }
    
    /**
     * Factory method to create EUR Money
     * 
     * @param amount monetary amount
     * @return Money instance in EUR
     */
    public static Money eur(double amount) {
        return of(amount, EUR);
    }
    
    /**
     * Add two Money amounts
     * 
     * @param other Money to add
     * @return new Money with sum
     * @throws IllegalArgumentException if currencies don't match
     */
    public Money add(Money other) {
        validateSameCurrency(other);
        return new Money(this.amount.add(other.amount), this.currency);
    }
    
    /**
     * Subtract Money amount
     * 
     * @param other Money to subtract
     * @return new Money with difference
     * @throws IllegalArgumentException if currencies don't match or result is negative
     */
    public Money subtract(Money other) {
        validateSameCurrency(other);
        BigDecimal result = this.amount.subtract(other.amount);
        return new Money(result, this.currency);
    }
    
    /**
     * Multiply Money by a factor
     * 
     * @param factor multiplication factor
     * @return new Money with product
     */
    public Money multiply(int factor) {
        return multiply(BigDecimal.valueOf(factor));
    }
    
    /**
     * Multiply Money by a BigDecimal factor
     * 
     * @param factor multiplication factor
     * @return new Money with product
     */
    public Money multiply(BigDecimal factor) {
        Objects.requireNonNull(factor, "Factor cannot be null");
        if (factor.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Factor cannot be negative: " + factor);
        }
        return new Money(this.amount.multiply(factor), this.currency);
    }
    
    /**
     * Calculate percentage of this Money
     * 
     * @param percentage percentage to calculate
     * @return new Money with percentage amount
     */
    public Money percentage(double percentage) {
        if (percentage < 0) {
            throw new IllegalArgumentException("Percentage cannot be negative: " + percentage);
        }
        BigDecimal factor = BigDecimal.valueOf(percentage).divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
        return new Money(this.amount.multiply(factor), this.currency);
    }
    
    /**
     * Check if this Money is greater than another
     * 
     * @param other Money to compare
     * @return true if this is greater than other
     */
    public boolean isGreaterThan(Money other) {
        validateSameCurrency(other);
        return this.amount.compareTo(other.amount) > 0;
    }
    
    /**
     * Check if this Money is less than another
     * 
     * @param other Money to compare
     * @return true if this is less than other
     */
    public boolean isLessThan(Money other) {
        validateSameCurrency(other);
        return this.amount.compareTo(other.amount) < 0;
    }
    
    /**
     * Check if this Money is zero
     * 
     * @return true if amount is zero
     */
    public boolean isZero() {
        return this.amount.compareTo(BigDecimal.ZERO) == 0;
    }
    
    /**
     * Check if this Money is positive
     * 
     * @return true if amount is greater than zero
     */
    public boolean isPositive() {
        return this.amount.compareTo(BigDecimal.ZERO) > 0;
    }
    
    /**
     * Get zero Money in the same currency
     * 
     * @return Money with zero amount in same currency
     */
    public Money zero() {
        return new Money(BigDecimal.ZERO, this.currency);
    }
    
    /**
     * Validate that two Money objects have the same currency
     * 
     * @param other Money to validate against
     * @throws IllegalArgumentException if currencies don't match
     */
    private void validateSameCurrency(Money other) {
        Objects.requireNonNull(other, "Money cannot be null");
        if (!this.currency.equals(other.currency)) {
            throw new IllegalArgumentException(
                String.format("Cannot operate on different currencies: %s and %s", 
                    this.currency.getCurrencyCode(), 
                    other.currency.getCurrencyCode())
            );
        }
    }
    
    /**
     * String representation of Money
     * 
     * @return formatted string with currency symbol
     */
    @Override
    public String toString() {
        return String.format("%s %s", currency.getCurrencyCode(), amount.toPlainString());
    }
}